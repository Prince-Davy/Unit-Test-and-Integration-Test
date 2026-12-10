import {Component, computed, signal, OnInit} from '@angular/core';
import {ReactiveFormsModule, FormControl, FormGroup, Validators} from '@angular/forms';
import {auth, request} from './auth';

type Gender = 'MALE' | 'FEMALE' | 'OTHER';
interface Student {id: number; name: string; email: string; gender: Gender;}

@Component({
  selector: 'app-root', standalone: true, imports: [ReactiveFormsModule],
  templateUrl: './app.component.html'
})
export class AppComponent implements OnInit {
  readonly students = signal<Student[]>([]);
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly notice = signal('');
  readonly query = signal('');
  readonly editing = signal<number|null>(null);
  readonly pendingDelete = signal<Student|null>(null);
  readonly editor = auth.hasRealmRole('student-editor');
  readonly username = auth.tokenParsed?.preferred_username ?? 'User';
  readonly form = new FormGroup({
    name: new FormControl('', {nonNullable:true, validators:[Validators.required, Validators.maxLength(120)]}),
    email: new FormControl('', {nonNullable:true, validators:[Validators.required, Validators.email, Validators.maxLength(254)]}),
    gender: new FormControl<Gender>('OTHER', {nonNullable:true})
  });
  readonly visible = computed(() => {
    const query = this.query().trim().toLowerCase();
    return this.students().filter(s => (s.name+' '+s.email).toLowerCase().includes(query));
  });
  ngOnInit() { void this.load(); }

  async load() {
    this.loading.set(true); this.error.set('');
    try { this.students.set(await request<Student[]>()); }
    catch (e) { this.error.set(e instanceof Error ? e.message : 'Unable to load records.'); }
    finally { this.loading.set(false); }
  }
  startEdit(s: Student) {
    this.editing.set(s.id);
    this.form.setValue({name:s.name,email:s.email,gender:s.gender});
    this.notice.set(''); this.error.set('');
  }
  cancel() { this.editing.set(null); this.form.reset({name:'',email:'',gender:'OTHER'}); }
  async save() {
    if (!this.editor || this.busy()) return;
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.busy.set(true); this.error.set(''); this.notice.set('');
    const id = this.editing();
    try {
      await request<Student>(id === null ? '' : '/'+id, {
        method:id === null ? 'POST' : 'PUT', body:JSON.stringify(this.form.getRawValue())
      });
      this.cancel();
      await this.load();
      if (!this.error()) this.notice.set(id === null ? 'Student added.' : 'Student updated.');
    } catch (e) { this.error.set(e instanceof Error ? e.message : 'Unable to save.'); }
    finally { this.busy.set(false); }
  }
  async remove() {
    const student = this.pendingDelete();
    if (!student || !this.editor || this.busy()) return;
    this.busy.set(true); this.error.set(''); this.notice.set('');
    try {
      await request<void>('/'+student.id,{method:'DELETE'});
      this.pendingDelete.set(null);
      if (this.editing() === student.id) this.cancel();
      await this.load();
      if (!this.error()) this.notice.set('Student deleted.');
    } catch (e) { this.error.set(e instanceof Error ? e.message : 'Unable to delete.'); }
    finally { this.busy.set(false); }
  }
  async logout() { await auth.logout({redirectUri:window.location.origin+'/'}); }
}
