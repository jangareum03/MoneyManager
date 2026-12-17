import { expect, Page } from '@playwright/test';

export async function expectErrorMessage(page: Page, message: string) {
    const errorMessage = page.locator('.message--error');

    await expect(errorMessage).toBeVisible();
    await expect(errorMessage).toHaveText(message);
}

export async function expectSuccessMessage(page: Page, message: string) {
    const successMessage = page.locator('.message--success');

    await expect(successMessage).toBeVisible();
    await expect(successMessage).toHaveText(message);
}

export async function expectElementCount(page:Page, selector:string, count: number) {
    await expect(page.locator(selector)).toHaveCount(count);
}

export async function expectTextNotExist(page: Page, message: string) {
    await expect(page.getByText(message)).toHaveCount(0);
}