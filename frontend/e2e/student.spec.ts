import {test, expect, Page} from '@playwright/test';
async function login(page:Page, user:string, password:string|undefined) {
  if (!password) throw new Error('Missing local test credential');
  await page.goto('/');
  await page.locator('#username').fill(user);
  await page.locator('#password').fill(password);
  await page.locator('#kc-login').click();
  await expect(page.getByRole('heading',{name:'Student directory'})).toBeVisible();
}
test('editor creates, searches, edits and deletes synthetic records',async ({page})=>{
  await login(page,'editor',process.env['DEMO_EDITOR_PASSWORD']);
  await page.getByLabel('Name',{exact:true}).fill('Portfolio Student');
  await page.getByLabel('Email',{exact:true}).fill('portfolio@example.test');
  await page.getByRole('button',{name:'Add student',exact:true}).click();
  await expect(page.getByText('Student added.')).toBeVisible();
  await page.getByLabel('Search students').fill('Portfolio Student');
  await expect(page.getByText('portfolio@example.test')).toBeVisible();
  await page.getByRole('button',{name:'Edit Portfolio Student'}).click();
  await page.getByLabel('Name',{exact:true}).fill('Updated Student');
  await page.getByRole('button',{name:'Save changes'}).click();
  await expect(page.getByText('Student updated.')).toBeVisible();
  await page.getByLabel('Search students').fill('Updated Student');
  await page.getByRole('button',{name:'Delete Updated Student'}).click();
  await page.getByRole('button',{name:'Confirm delete'}).click();
  await expect(page.getByText('Student deleted.')).toBeVisible();
  await expect(page.getByText('No students found')).toBeVisible();
});
test('reader can read but cannot edit',async ({page})=>{
  await login(page,'reader',process.env['DEMO_READER_PASSWORD']);
  await expect(page.getByText('Read only',{exact:true})).toBeVisible();
  await expect(page.getByRole('button',{name:'Add student'})).toHaveCount(0);
  await expect(page.getByLabel('Search students')).toBeVisible();
});
