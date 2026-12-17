import { test, expect, Page} from "@playwright/test";

test.beforeEach(async ({page}) => {
    await page.goto('/signup');
});

test.describe('회원가입 입력란 테스트', () => {

    async function createInput(page: Page, ...classNames: string[]) {
        await page.evaluate((classes) => {
            const input = document.createElement("input");

            input.id = 'test-input';
            input.classList.add(...classes);

            document.body.appendChild(input);

        }, classNames);
    }

    test('기본 상태는 회색 테두리로 표시된다.', async ({ page }) => {
        await createInput(page, 'signup-page__input');

        const input = page.locator('#test-input');

        await expect(input).toHaveCSS(
            'border-color',
            'rgb(174, 169, 169)'
        );
    });

    test('포커스 시 청록색 테두리로 표시된다.', async ({ page }) => {
        await createInput(page, 'signup-page__input');

        const input = page.locator('#test-input');

        await input.focus();

        await expect(input).toHaveCSS(
            'border-color',
            'rgb(20, 145, 138)'
        );
    });

    test('오류 클래스 적용 시 빨간색 테두리로 표시된다.', async ({ page }) => {
        await createInput(page, 'signup-page__input', 'signup-page__input--error');

        const input = page.locator('#test-input');

        await expect(input).toHaveCSS(
            'border-color',
            'rgb(210, 24, 13)'
        );
    });

    test('성공 클래스 적용 시 초록색 테두리로 표시된다.', async ({ page }) => {
        await createInput(page, 'signup-page__input', 'signup-page__input--success');

        const input = page.locator('#test-input');

        await expect(input).toHaveCSS(
            'border-color',
            'rgb(20, 83, 41)'
        );
    });

});


test.describe('회원가입 안내 메시지 테스트', () => {

    async function createMessage(page: Page, className: string) {
        await page.evaluate((className) => {
            const message = document.createElement("p");

            message.id = 'test-message';
            message.classList.add('message', className);

            document.body.appendChild(message);
        }, className);
    }

    test('오류 메시지는 빨간색으로 표시된다.', async ({ page }) => {
        await createMessage(page, 'message--error');

        const message = page.locator('#test-message');

        await expect(message).toHaveCSS(
            'color',
            'rgb(210, 24, 13)'
        );
    });

    test('성공 메시지는 초록색으로 표시된다.', async ({ page }) => {
        await createMessage(page, 'message--success');

        const message = page.locator('#test-message');

        await expect(message).toHaveCSS(
            'color',
            'rgb(20, 83, 41)'
        );
    });

    test.describe('인증코드 타이머 테스트', () => {

        test.beforeEach(async ({page}) => {
            await page.route('**/api/email-verifications', async route => {
                await route.fulfill({
                    status: 200,
                    contentType: 'application/json',
                    body: JSON.stringify({
                        message: "입력하신 이메일로 인증번호를 전송했습니다. 이메일을 확인해주세요."
                    })
                });
            });

            const email = page.getByLabel('이메일', {exact: true});
            const button = page.getByRole('button', {name: '전송'});

            await email.fill('test123@example.com');
            await button.click();
        });

        test('타이머 색상은 빨간색이다.', async ({ page }) => {
            const timer = page.locator('.signup-page__timer');

            await expect(timer).toHaveCSS('color', 'rgb(210, 24, 13)');
        });

        test('타이머는 인증코드 필드 우측에 표시된다.', async ({ page }) => {
            const input = page.locator('.signup-page__code-group .signup-page__input');
            const timer = page.locator('.signup-page__timer');

            const inputBox = await input.boundingBox();
            const timerBox = await timer.boundingBox();

            expect(inputBox).not.toBeNull();
            expect(timerBox).not.toBeNull();

            if(!inputBox || !timerBox) {
                throw new Error('입력필드 또는 타이머의 위치를 확인할 수 없다.');
            }

            expect(timerBox.x).toBeGreaterThanOrEqual(inputBox.x);
            expect(timerBox.y).toBeGreaterThanOrEqual(inputBox.y);

            expect(timerBox.x + timerBox.width).toBeLessThanOrEqual(inputBox.x + inputBox.width);
            expect(timerBox.y + timerBox.height).toBeLessThanOrEqual(inputBox.y + inputBox.height);

            expect(timerBox.x + timerBox.width / 2).toBeGreaterThan(inputBox.x + inputBox.width / 2);
        });

    });

});