import { Page } from "@playwright/test";

export const getSignupInput = (page: Page, name: string) => {
    return page.getByLabel(name, {exact: true});
}

export const getDuplicationButton = (page: Page) => {
    return page.getByRole('button', {name: '중복 확인'});
};

export const getEmailSendButton = (page:Page) => {
    return page.getByRole('button', {name: '전송'});
}

export const getEmailCodeInput = (page:Page) => {
    return page.locator('.signup-page__code-group .signup-page__input')
}

export const getTimer = (page:Page) => {
    return page.locator('#timer');
}