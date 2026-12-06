/* =================================================
    정규식
==================================================*/
const passwordRegex = /^(?:(?=.*[A-Za-z])(?=.*[0-9])|(?=.*[A-Za-z])(?=.*[!#%^*]))[A-Za-z0-9!#%^*]{8,20}$/;


/* =================================================
    상태 변수
==================================================*/
//회원가입 가능 여부
const canSubmit = {
    id: false,
    pwd: false,
    name: false,
    email: false
};

//아이디 중복 확인 요청 관리
let lastUsername = null;
let usernameController = null;

//비밀번호 입력 상태
const pwdState = {
    valid: false,
    confirm: false
};



/* =================================================
    DOM 요소 변수
==================================================*/
let signupElements = {};


/* =================================================
    페이지 초기화
==================================================*/
document.addEventListener("DOMContentLoaded", initSignupPage);

function initSignupPage() {
    initElements();

    initEvent();
}

//DOM 요소 초기화
function initElements() {
    signupElements = {
        username: document.getElementById('username'),
        password: document.getElementById('password'),
        confirm: document.getElementById('re-password')
    };
}


/* =================================================
    이벤트 등록
==================================================*/
function initEvent() {
    document.addEventListener("click", onClick);
    document.addEventListener('input', onInput);
    document.addEventListener('focusout', onFocusOut);
}


/* =================================================
    이벤트 처리
==================================================*/
function onClick(event) {
    const target = event.target;

    if(!(target instanceof Element)) {
        return;
    }

    //버튼 요소 처리
    const button = target.closest('button');
    if(button) {
        handleButtonClick(button);
    }
}

function onInput(event) {
    const target = event.target;

    if(!(target instanceof HTMLInputElement)) {
        return;
    }

    handleInputChange(target);
}

function onFocusOut(event) {
    const target = event.target;

    if(!(target instanceof HTMLInputElement)) {
        return;
    }

    handleInputFocusOut(target);
}


/* =================================================
    이벤트 분기
==================================================*/
function handleButtonClick(button) {
    const action = button.dataset.action;

    if(action === 'username-duplication') {
        handleUsernameDuplication();
    }
}

// 입력필드 값 변경
function handleInputChange(input) {
    switch (input) {
        case signupElements.username:
            handleUsernameInput();
            break;
        case signupElements.password:
        case signupElements.confirm:
            handlePasswordInput();
            break;
    }

    removeFieldMessage(input.parentElement);
}

function handleUsernameInput() {
    lastUsername = null;
    canSubmit.id = false;

    cancelUsernameRequest();
}

function handlePasswordInput() {
    pwdState.pwd = false;
    pwdState.confirm = false;
}

//입력필드 포커스 아웃
function handleInputFocusOut(input) {
    if(input === signupElements.password) {
        validatePassword(input);

        //비밀번호 확인 메시지 초기화
        removeFieldMessage(signupElements.confirm.parentElement);

        //비밀번호가 유효하고 확인값이 입력된 경우 재검증
        if(pwdState.valid && signupElements.confirm.value) {
            validateConfirmPassword(signupElements.confirm);
        }
    }else if(input === signupElements.confirm) {
        validateConfirmPassword(input);
    }
}


/* =================================================
    아이디 중복 확인
==================================================*/
function handleUsernameDuplication() {
    const input = signupElements.username;
    const username = input.value.trim();

    //아이디 미입력
    if(!username) {
        renderFieldMessage(input.parentElement, Message.page('usernameRequired'));
        return;
    }

    //기존 입력값과 동일하면 종료
    if(username === lastUsername) {
        return;
    }

    requestUsernameAvailability(username, input);
}

// 아이디 중복 확인 요청
async function requestUsernameAvailability(username, input) {
    cancelUsernameRequest();

    const controller = new AbortController();
    usernameController = controller;

    try {
        const response = await fetchUsernameAvailability(username, controller.signal);

        //최신 요청인지 확인
        if(!isCurrentUsernameRequest(controller, input, username)) {
            return;
        }

        await handleUsernameAvailabilityResponse(response, input);
    }catch (error) {
        if(error.name === "AbortError") return;

        if(!isCurrentUsernameRequest(controller, input, username)) {
            return;
        }

        showAlert(Message.page('networkError'), input.parentElement);
    }finally {
        if(usernameController === controller) {
            usernameController = null;
        }
    }
}

//아이디 사용 가능 여부 api
async function fetchUsernameAvailability(username, signal) {
    const params = new URLSearchParams({username});

    return fetch(
        `/api/accounts/username-availability?${params}`,
        {
            headers: {
                'Accept': 'application/json',
            },
            signal
        }
    );
}

// 아이디 중복 확인 응답
async function handleUsernameAvailabilityResponse(response, input) {
    const { message, data } = await response.json();

    if(!response.ok) {
        if(response.status === 400) {
            renderFieldMessage(input.parentElement, message);
            return;
        }

        showAlert(message, input);
        return;
    }

    if (!data) {
        showAlert(Message.page('networkError'), input.parentElement);
        return;
    }

    const available = data.available;
    const type = available ? 'success' : 'error';

    renderFieldMessage(input.parentElement, message, type);

    lastUsername = available ? input.value.trim() : null;
    canSubmit.id = available;
}

// 이전 요청 취소
function cancelUsernameRequest() {
    usernameController?.abort();
}

// 요청 유효성 확인
function isCurrentUsernameRequest(controller, input, username) {
    return usernameController === controller
        && input.value.trim() === username;
}


/* =================================================
    비밀번호 이중 확인
==================================================*/
function validatePassword(input) {
    const password = input.value.trim();

    const message = validatePasswordValue(password);

    pwdState.valid = message === null;

    if(message) {
        renderFieldMessage(input.parentElement, message);
        return;
    }

    clearInputState(input.parentElement);
}

function validateConfirmPassword(input) {
    const password = signupElements.password.value.trim();
    const rePassword = input.value.trim();

    if(!pwdState.valid) {
        validatePassword(signupElements.password);
        return;
    }

    if(password !== rePassword) {
        renderFieldMessage(input.parentElement, Message.page('passwordMismatch'));
        return;
    }

    pwdState.confirm = true;
    renderFieldMessage(input.parentElement, Message.page('passwordMatch'), 'success');
}

function validatePasswordValue(password) {
    if(password === "") {
        return Message.page("passwordRequired");
    }

    if(!isValidPasswordLength(password)) {
        return Message.page("passwordLength");
    }

    if(!isValidPasswordFormat(password)) {
        return Message.page("passwordFormat");
    }

    return null;
}

function isValidPasswordLength(password) {
    return password.length >= 8 && password.length <= 20;
}

function isValidPasswordFormat(password) {
    return passwordRegex.test(password);
}


/* =================================================
    화면 랜더링
==================================================*/
function renderFieldMessage(parent, text, type="error") {
    setInputState(parent, type);

    MessageUI.render(parent, text, type);
}

function removeFieldMessage(parent) {
    MessageUI.remove(parent);
    clearInputState(parent);
}

function showAlert(text, field) {
    alert(text);
    clearInputState(field);

    ClassUtil.add(
        field.querySelector('.form__input'),
        'form__input--error',
    );
}


/* =================================================
    보조 함수
==================================================*/
function setInputState(parent, type) {
    const inputs = parent.querySelectorAll('.form-input');

    inputs.forEach(input => {
        updateInputState(input, type);
    });
}

function clearInputState(parent) {
    const inputs = parent.querySelectorAll('.form-input');

    inputs.forEach(input => {
        updateInputState(input);
    });
}

function updateInputState(input, type) {
    ClassUtil.remove(input, 'form-input--error');
    ClassUtil.remove(input, 'form-input--success');

    if(type) {
        ClassUtil.add(input, `form-input--${type}`);
    }
}