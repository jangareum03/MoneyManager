import { test, expect } from "@playwright/test";

test.describe('Input 컴포넌트 테스트', () => {

    test.beforeEach(async ({page}) => {
        await page.goto("/test/components");

        page.on('console', message => {
            if (message.type() === 'error') {
                console.log('[Console Error]', message.text());
            }
        });

        page.on('requestfailed', request => {
            console.log(
                '[Request Failed]',
                request.url(),
                request.failure()?.errorText
            );
        });

        await page.goto('/test/components');
    });

    test('Input 기본 상태 스타일', async ({ page }) => {
        const input = page.getByTestId('input-default');

        await expect(input).toHaveCSS('background-color', 'rgb(255, 255, 255)');
        await expect(input).toHaveCSS('border-color', 'rgb(209, 213, 219)');
        await expect(input).toHaveCSS('border-radius', '5px');

        //입력한 글자 색상
        await input.fill('test123');
        await expect(input).toHaveCSS('color', 'rgb(52, 75, 73)');

        //placeholder 문구 색상
        const placeholder = await input.evaluate((element) => {
            return window.getComputedStyle(element, '::placeholder');
        });

        expect(placeholder.color).toBe('rgb(156, 163, 175)');
    });

    test('Input hover 상태 스타일', async ({ page }) => {
        const input = page.getByTestId('input-default');

        await input.hover();

        await expect(input).toHaveCSS('background-color', 'rgb(255, 255, 255)');
        await expect(input).toHaveCSS('border-color', 'rgb(156, 163, 175)');
    });

    test('Input focus 상태 스타일', async ({ page }) => {
        const input = page.getByTestId('input-default');

        await input.focus();

        await expect(input).toHaveCSS('background-color', 'rgb(255, 255, 255)');
        await expect(input).toHaveCSS('border-color', 'rgb(13, 148, 136)');
    });

    test('Input disabled 상태 스타일', async ({ page }) => {
        const input = page.getByTestId('input-disabled');

        await expect(input).toHaveCSS('background-color', 'rgb(243, 244, 246)');
    });

});