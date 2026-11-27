import { Page } from '@playwright/test';

export async function mockEmailDuplication(page: Page) {
    await page.route('**/api/accounts/email-availability', async route => {
        await route.fulfill({
            status: 200,
            contentType : 'application/json',
            body: JSON.stringify({
                code: null,
                message: null,
                data: {
                    "available" : true
                }
            })
        });
    });
}

export async function mockEmailSend(page:Page, {
    status = 200,
    code = '',
    message = '입력하신 이메일로 인증번호를 전송했습니다. 이메일을 확인해주세요.'
} = {}) {
    await page.route('**/api/email-verifications', async route => {
        await route.fulfill({
            status,
            contentType: 'application/json',
            body: JSON.stringify({
                message,
                code
            })
        });
    });
}

export async function mockEmailConfirmation(page:Page, {
    status = 200,
    code = '',
    message = '이메일 인증이 완료되었습니다.'
} = {}) {
    await page.route('**/api/email-verifications/confirmations', async route => {
        await route.fulfill({
            status,
            contentType: 'application/json',
            body: JSON.stringify({
                message,
                code
            })
        })
    });
}