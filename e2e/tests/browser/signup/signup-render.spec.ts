import { test, expect } from '@playwright/test';

test.beforeEach(async ({page}) => {
    await page.goto('/signup');
});


test.describe('화면 요소', () => {

    test('제목이 표시된다.', async ({page}) => {
        await expect(
            page.getByRole('heading', {name: '회원가입', level: 1}),
        ).toBeVisible();

        await expect(
            page.getByText('돈 매니저', {exact: true})
        ).toBeVisible();
    });

    test('입력폼이 표시된다.', async ({page}) => {
        const signupBox = page.locator('.signup-page');

        const box = await signupBox.boundingBox();
        const viewport = page.viewportSize();

        if(!box) {
            throw new Error('회원가입 요소가 없습니다.');
        }

        if(!viewport) {
            throw new Error('화면 요소가 없습니다.');
        }

        const boxCenterX = box.x + box.width / 2;
        const boxCenterY = box.y + box.height / 2;

        const viewCenterX = viewport.width / 2;
        const viewCenterY = viewport.height / 2;

        expect(boxCenterX).toBeCloseTo(viewCenterX, 0);
        expect(boxCenterY).toBeCloseTo(viewCenterY, 0);
    });

});


test.describe('입력 요소', () => {

    const fields = [
        {
            label: '아이디',
            placeholder: '아이디를 입력해주세요.',
            type: 'text'
        },
        {
            label: '비밀번호',
            placeholder: '비밀번호를 입력해주세요.',
            type: 'password'
        },
        {
            label: '비밀번호 확인',
            placeholder: '비밀번호를 재입력해주세요.',
            type: 'password'
        },
        {
            label: '이름',
            placeholder: '이름을 입력해주세요.',
            type: 'text'
        },
        {
            label: '생년월일',
            placeholder: '생년월일을 입력해주세요. (ex. 19950101)',
            type: 'text'
        },
        {
            label: '이메일',
            placeholder: '이메일을 입력해주세요.',
            type: 'email'
        }
    ];

    test('모든 입력필드가 표시된다.', async ({ page }) => {
        for (const field of fields) {
            const input = page.getByLabel(
                new RegExp(`^${field.label}\\*?$`)
            );

            await expect(input).toBeVisible();

            await expect(input).toHaveAttribute('placeholder', field.placeholder);

            await expect(input).toHaveAttribute('type', field.type);
        }
    });

    test('필수 입력필드가 표시된다.', async ({ page }) => {
        const requiredLabels = page.locator('.signup-page__label--required');

        await expect(requiredLabels).toHaveCount(4);

        await expect(requiredLabels).toHaveText([
            /^아이디$/,
            /^비밀번호$/,
            /^이름$/,
            /^이메일$/
        ]);
    });

});


test.describe('선택 요소', () => {

    test('성별 라디오 버튼이 표시된다.', async ({page}) => {
        const genderGroup = page.locator('.signup-page__gender-group');

        await expect(genderGroup).toBeVisible();

        //라디오 버튼 개수 확인
        const radios = genderGroup.getByRole('radio');

        await expect(radios).toHaveCount(3);

        //개별 라디오 버튼 표시 확인
        await expect(genderGroup.getByRole('radio', {name: '선택없음'})).toBeVisible();
        await expect(genderGroup.getByRole('radio', {name: '남자'})).toBeVisible();
        await expect(genderGroup.getByRole('radio', {name: '여자'})).toBeVisible();
    });

    test('성별은 기본적으로 선택없음이 선택된다.', async ({ page }) => {
        const genderGroup = page.locator('.signup-page__gender-group');

        await expect(genderGroup.getByRole('radio', {name: '선택없음'})).toBeChecked();
        await expect(genderGroup.getByRole('radio', {name: '남자'})).not.toBeChecked();
        await expect(genderGroup.getByRole('radio', {name: '여자'})).not.toBeChecked();
    });

    test('남자를 선택하면 남자만 선택된다.', async ({ page }) => {
        const genderGroup = page.locator('.signup-page__gender-group');

        const genderNone = genderGroup.getByRole('radio', {name: '선택없음'});
        const genderMale = genderGroup.getByRole('radio', {name: '남자'});
        const genderFemale = genderGroup.getByRole('radio', {name: '여자'});

        await genderMale.check();

        await expect(genderMale).toBeChecked();
        await expect(genderNone).not.toBeChecked();
        await expect(genderFemale).not.toBeChecked();
    });

});


test.describe('버튼 요소', () => {

    test('전송, 취소, 가입 버튼이 표시된다.', async ({ page }) => {
        const buttonGroup = page.getByRole('button');

        //버튼 개수 확인
        await expect(buttonGroup).toHaveCount(3);

        //각 버튼 요소 확인
        await expect(page.getByRole('button', {name: '전송'})).toBeVisible();
        await expect(page.getByRole('button', {name: '취소'})).toBeVisible();
        await expect(page.getByRole('button', {name: '가입'})).toBeVisible();
    });

});