import {expect, Locator, Page} from '@playwright/test';

export async function expectErrorMessage(target: Page | Locator, message: string) {
    const errorMessage = target.locator('.message--error');

    await expect(errorMessage).toBeVisible();
    await expect(errorMessage).toHaveText(message);
}

export async function expectSuccessMessage(target: Page | Locator, message: string) {
    const successMessage = target.locator('.message--success');

    await expect(successMessage).toBeVisible();
    await expect(successMessage).toHaveText(message);
}

export async function expectElementCount(target:Page | Locator, selector:string, count: number) {
    await expect(target.locator(selector)).toHaveCount(count);
}

export async function expectTextNotExist(page: Page, message: string) {
    await expect(page.getByText(message)).toHaveCount(0);
}