import { Page } from "@playwright/test";

export const getSignupInput = (page: Page, name: string) => {
    return page.getByLabel(name, {exact: true});
}

export const getDuplicationButton = (page: Page) => {
    return page.getByRole('button', {name: '중복 확인'});
};

export const getEmailSendButton = (page:Page) => {
    return page.getByRole('button', {name: '발송'});
}

export const getEmailVerificationButton = (page:Page)=> {
    return page.getByRole('button', {name: '인증하기'});
}

export const getSubmitButton = (page:Page) => {
    return page.getByRole('button', {name: '회원가입'});
}

export const getTimer = (page:Page) => {
    return page.locator('#timer');
}