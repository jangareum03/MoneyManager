/* =================================================
    정규식  및 상태 변수
==================================================*/
//정규식
const passwordRegex = /^(?:(?=.*[A-Za-z])(?=.*[0-9])|(?=.*[A-Za-z])(?=.*[!#%^*]))[A-Za-z0-9!#%^*]{8,20}$/;
const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9-]+(?:\.[a-zA-Z0-9-]+)+$/;

// 상태변수
const canSubmit = {
    username: false,
    pwd: false,
    name: false,
    email: false,
    birthdate: true
};

const pwdState = {
    valid: false,
    confirm: false
};

const emailState = {
    isAvailable: false,
    isSent: false,
    isVerified: false
};

let lastUsername = null;
let usernameController = null;

let emailController = null;

let timerId = null;
let unlockTimerId = null;

//DOM 요소 변수
let signupElements = {};


/* =================================================
   페이지 초기화
==================================================*/
document.addEventListener("DOMContentLoaded", initSignupPage);

function initSignupPage() {
    initElements();
    initEvent();
}

function initElements() {
    signupElements = {
        username: document.getElementById('username'),
        password: document.getElementById('password'),
        confirm: document.getElementById('re-password'),
        name: document.getElementById('name'),
        email: document.getElementById('email'),
        birthdate: document.getElementById('birth'),
        sendButton: document.querySelector('[data-action="send-verification"]')
    };
}


/* =================================================
   이벤트 등록 및 이벤트 전달
==================================================*/
function initEvent() {
    document.addEventListener("click", onClick);
    document.addEventListener('input', onInput);
    document.addEventListener('focusout', onFocusOut);

    document.addEventListener('submit', handleSubmit);
}

//클릭 이벤트
function onClick(event) {
    const target = event.target;

    if(!(target instanceof Element)) {
        return;
    }

    const button = target.closest('button');
    if(button) {
        handleButtonClick(button);
    }
}

//변경 이벤트
function onInput(event) {
    const target = event.target;

    if(!(target instanceof HTMLInputElement)) {
        return;
    }

    handleInput(target);
}

//포커스 아웃 이벤트
function onFocusOut(event) {
    const target = event.target;

    if(!(target instanceof HTMLInputElement)) {
        return;
    }

    handleInputFocusOut(target);
}


/* =================================================
   이벤트별 처리
==================================================*/
function handleButtonClick(button) {
    const action = button.dataset.action;

    switch (action) {
        case 'username-duplication':
            handleUsernameDuplication();
            break;
        case 'send-verification':
            void handleSendVerification();
            break;
        case 'verify-email':
            handleCodeVerification();
            break;
    }
}

function handleInput(input) {
    switch (input) {
        case signupElements.username:
            handleUsernameInput();
            break;
        case signupElements.password:
        case signupElements.confirm:
            handlePasswordInput();
            break;
        case signupElements.name:
            canSubmit.name = false;
            break;
    }

    removeFieldMessage(input.parentElement);
}

function handleUsernameInput() {
    lastUsername = null;
    canSubmit.username = false;

    cancelUsernameRequest();
}

function handlePasswordInput() {
    pwdState.pwd = false;
    pwdState.confirm = false;
}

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
    }else if(input === signupElements.name) {
        validateName(input);
    }else if(input === signupElements.birthdate) {
        validateBirthdate(input);
    }
}

function handleSubmit(event) {
    const form = event.target;

    if(!form.matches('.signup__form')) {
        return;
    }

    event.preventDefault();

    //회원가입 가능 여부 확인
    const canSubmit = checkSignup();

    if(!canSubmit) {
        showAlert(Message.page('requiredError'));
        return;
    }

    void submitForm();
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

    void requestUsernameAvailability(username, input);
}

// API 요청 및 응답 처리 흐름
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

        void handleUsernameAvailabilityResponse(response, input);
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

// API 응답 결과 처리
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
    canSubmit.username = available;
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
    비밀번호 검증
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
    이메일 전송
==================================================*/
async function handleSendVerification() {
    const emailInput = signupElements.email;

    if(!validateEmailField(emailInput)) {
        return;
    }

    //이메일 중복 여부 확인
    emailState.isAvailable = await checkEmailDuplication(emailInput);

    if(!emailState.isAvailable) {
        return;
    }

    //이메일 인증번호 전송
    await sendVerificationCode(emailInput);
}

function validateEmailField(emailInput) {
    const message = validateEmailValue(emailInput.value);

    if(message) {
        renderFieldMessage(emailInput.parentElement, message);
        return false;
    }

    return true;
}

function validateEmailValue(email) {
    const value = email.trim();

    if(value === "") {
        return Message.page("emailRequired");
    }

    if(!isValidEmailFormat(value)) {
        return Message.page("emailFormat");
    }

    return null;
}

function isValidEmailFormat(email) {
    return emailRegex.test(email);
}

//이메일 중복 확인 요청
async function checkEmailDuplication(emailInput) {
    const value = emailInput.value.trim();

    const controller = new AbortController();
    emailController = controller;

    try{
        const response = await fetchEmailAvailability(value, controller.signal);

        //최신 요청인지 확인
        if(!isCurrentEmailRequest(controller, emailInput, value)) {
            return false;
        }

        //응답 처리
        const result = await response.json();

        return handleEmailAvailabilityResponse(response, result, emailInput);
    }catch(error) {
        if(error.name === "AbortError") {
            return false;
        }

        if(!isCurrentEmailRequest(controller, emailInput, value)) {
            return false;
        }

        showAlert(Message.page('networkError'), emailInput.parentElement);
        return false;
    }finally {
        if(emailController === controller) {
            emailController = null;
        }
    }
}

//이메일 중복 확인 응답 처리
function handleEmailAvailabilityResponse(response, result, emailInput) {
    const {message, data} = result;

    if(!response.ok) {
        if(response.status === 400) {
            renderFieldMessage(emailInput.parentElement, message);
            return false;
        }

        showAlert(message, emailInput);
        return false;
    }

    if(!data) {
        showAlert(Message.page('networkError'), emailInput.parentElement);
        return false;
    }

    const available = data.available;
    const type = available ? 'success' : 'error';

    renderFieldMessage(emailInput.parentElement, message, type);

    return available;
}

function isCurrentEmailRequest(controller, input, email) {
    return emailController === controller
        && input.value.trim() === email;
}

// 인증번호 발송 요청
async function sendVerificationCode(emailInput) {
    const value = emailInput.value.trim();

    try{
        const response = await fetchSendingCode(value);
        const { code, message } = await response.json();

        if(!response.ok) {
            emailState.isSent = false;
            handleSendingCodeError(response, code, message, emailInput);

            return;
        }

        handleEmailVerificationStarted(emailInput, message);
    }catch(error) {
        showAlert(Message.page('networkError'), emailInput.parentElement);
    }
}

// 인증번호 발송 오류 처리
function handleSendingCodeError(response, code, message, emailInput) {
    if(response.status === 422) {
        if(code === 'API_REJECTED') {
            renderFieldMessage(emailInput.parentElement, message);
            return;
        }

        if(code === 'LIMIT_EXCEEDED') {
            renderFieldMessage(emailInput.parentElement, message);
            startEmailSendingCooldown(5 * 60 * 1000);

            return;
        }
    }

    showAlert(Message.page('networkError'), emailInput.parentElement);
}

// 인증번호 발송 성공 처리
function handleEmailVerificationStarted(emailInput, message) {
    emailState.isSent = true;
    setEmailFieldDisabled(true);

    renderFieldMessage(emailInput.parentElement, message, 'success');
    renderEmailCodeElement(emailInput);

    startTimer(60 * 10, handleTimerExpired);
}

// 인증번호 발송 제한 시간 처리
function startEmailSendingCooldown(time) {
    setEmailFieldDisabled(true);

    unlockTimerId = setTimeout(() => {
        setEmailFieldDisabled(false);

        unlockTimerId = null;
    }, time);
}

//인증번호 입력 제한 시간 만료 처리
function handleTimerExpired() {
    setEmailFieldDisabled(false);

    removeEmailCodeElement();
    renderFieldMessage(signupElements.email.parentElement, Message.page("codeExpired"));
}

function setEmailFieldDisabled(disabled) {
    signupElements.email.disabled = disabled;
    signupElements.sendButton.disabled = disabled;
}

// 인증번호 입력 요소 생성
function createEmailCodeElement() {
    const group = createElement('div', {className: 'signup__group'});

    const label = createElement('label', {
        className: 'signup__label signup__label--required',
        textContent: '인증번호',
        attributes: {
            for: 'verification-code'
        }
    });

    const verification = createElement('div', {className: 'signup__verification'});

    const field = createElement('div', {className: 'signup__field'});

    const wrapper = createElement('div', {className: 'signup__input-wrap'});

    const input = createElement('input', {
        username: 'verification-code',
        className: 'form-input',
        attributes: {
            type: 'text',
            name: 'verificationCode',
            placeholder: '인증번호를 입력해주세요.',
            autocomplete: 'one-time-code'
        }
    });

    const info = createElement('div', {className: 'signup__input-info'});

    const timer = createElement('output', {
        username: 'timer',
        className: 'signup__timer'
    });

    const button = createElement('button', {
        className: 'button button--secondary button--medium',
        textContent: '인증하기',
        attributes: {
            type: 'button',
            'data-action': 'verify-email'
        }
    });

    info.appendChild(timer);

    wrapper.append(input, info);

    field.append(wrapper, button);

    verification.appendChild(field);

    group.append(label, verification);

    return group;
}

function renderEmailCodeElement(emailInput) {
    const parent = emailInput.closest('.signup__group');

    if(!parent || parent.nextElementSibling?.querySelector('#verification-code')) {
        return;
    }

    const element = createEmailCodeElement();

    parent.after(element);
}

function removeEmailCodeElement() {
    const codeInput = document.getElementById('verification-code');

    if(!codeInput) {
        return;
    }

    const group = codeInput.closest('.signup__group');
    group.remove();
}


/* =================================================
    이메일 인증번호 인증
==================================================*/
function handleCodeVerification() {
    const codeInput = document.getElementById('verification-code');

    if(!validateEmailCodeField(codeInput)) {
        return;
    }

    //인증코드 일치 확인
    void verifyEmailCode(codeInput);
}


function validateEmailCodeField(codeInput) {
    const message = validateEmailCodeValue(codeInput.value);

    if(message) {
        renderFieldMessage(codeInput.parentElement, message);
        return false;
    }

    return true;
}

function validateEmailCodeValue(code) {
    const value = code.trim();

    if(value === "") {
        return Message.page("codeRequired");
    }

    if(!/^\d{6}$/.test(value)) {
        return Message.page("codeFormat");
    }

    return null;
}

async function verifyEmailCode(codeInput) {
    const emailValue = signupElements.email.value.trim();
    const value = codeInput.value.trim();

    try{
        const response = await fetchEmailCodeVerification(emailValue, value);
        const { code, message } = await response.json();

        if(!response.ok) {
            handleVerifyCodeError(response, code, message, codeInput);

            return;
        }

        removeEmailCodeElement();
        renderFieldMessage(signupElements.email.parentElement, message, 'success');

        emailState.isVerified = true;
    }catch(error) {
        showAlert(Message.page('networkError'), codeInput.parentElement);
    }
}

function handleVerifyCodeError(response, code, message, codeInput) {
    emailState.isVerified = false;

    if(response.status === 422) {
        if(code === 'MISMATCH') {
            renderFieldMessage(codeInput.parentElement, message);

            return;
        }else if(code === 'DATA_EXPIRED') {
            emailState.isAvailable = false;
            emailState.isSent = false;

            handleVerificationExpired(message);

            return;
        }
    }

    showAlert(Message.page('networkError'), codeInput.parentElement);
}

function handleVerificationExpired(message) {
    removeEmailCodeElement();
    setEmailFieldDisabled(false);

    renderFieldMessage(signupElements.email.parentElement, message);
}


/* =================================================
    생년월일 확인
==================================================*/
function validateBirthdate(birthInput) {
    const birthValue = birthInput.value;

    //생년월일 미입력 시 종료
    if(!(birthValue || birthValue.trim())) {
        canSubmit.birthdate = true;

        removeFieldMessage(birthInput.parentElement);
        return;
    }

    const message = validateBirthdateValue(birthValue);
    if(message) {
        canSubmit.birthdate = false;

        renderFieldMessage(birthInput.parentElement, message);
        return;
    }

    removeFieldMessage(birthInput.parentElement);
}

function validateBirthdateValue(birth) {
    const value = birth.trim();

    if(!/^[0-9]{8}$/.test(value)) {
        return Message.page('birthFormat');
    }

    return null;
}


/* =================================================
    회원가입
==================================================*/
function checkSignup() {
    //필수값 확인
    if(!canSubmit.username) {
        renderFieldMessage(signupElements.username.parentElement, '아이디를 확인해주세요.');
    }

    if(!canSubmit.pwd) {
        renderFieldMessage(signupElements.password.parentElement, '비밀번호를 확인해주세요.');
    }

    if(!canSubmit.name) {
        renderFieldMessage(signupElements.name.parentElement, '이름을 확인해주세요.');
    }

    if(!canSubmit.email) {
        renderFieldMessage(signupElements.email.parentElement, '이메일을 확인해주세요.');
    }

    return Object.values(canSubmit).every(value => value === true);
}

async function submitForm() {
    const request = getSignupRequest();

    try {
        const response = await fetchSignup(request);

        if(!response.ok) {
            const error = await response.json();
            handleSubmitError(error);

            return;
        }

        handleSubmitSuccess(response.json());
    }catch(error) {
        showAlert(Message.page('networkError'));
    }
}

function getSignupRequest() {
    return {
        'username' : signupElements.username.value.trim(),
        'password' : signupElements.password.value.trim(),
        'name' : signupElements.name.value.trim(),
        'birthdate' : signupElements.birthdate.value.trim(),
        'email' : signupElements.email.value.trim(),
        'gender' : getGender()
    };
}

function getGender() {
    return document.querySelector(
        'input[name="gender"]:checked'
    )?.value ?? 'n';
}

function handleSubmitSuccess(result) {
    const { message, next } = result;

    showAlert(message);

    location.href = next;
}

function handleSubmitError(error) {
    const { message, code, errors } = error;

    //알럿 표시
    showAlert(message);

    if(code === 'API_ERROR') {
        return;
    }

    //각각 필드 오류 표시
    Object.entries(errors ?? {}).forEach(([key, value]) => {
        const field = signupElements[key];

        if(!field) {
            return;
        }

        renderFieldMessage(field.parentElement, value);
    });
}

/* =================================================
    이름 검증
==================================================*/
function validateName(nameInput) {
    const nameValue = nameInput.value;

    const message = validateNameValue(nameValue);
    if(message) {
        canSubmit.name = false;

        renderFieldMessage(nameInput.parentElement, message);
        return;
    }

    canSubmit.name = true;
    removeFieldMessage(nameInput.parentElement);
}

function validateNameValue(name) {
    const value = name.trim();

    if(!value) {
        return Message.page('nameRequired');
    }

    const length = value.length;
    if(length < 2 || length > 5) {
        return Message.page('nameLength');
    }

    if(!/^[가-힣]{2,5}$/.test(value)) {
        return Message.page('nameFormat');
    }

    return null;
}

/* =================================================
    API 통신
==================================================*/
function fetchUsernameAvailability(username, signal) {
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

function fetchEmailAvailability(email, signal) {
    const params = new URLSearchParams({email});

    return fetch(
        `/api/accounts/email-availability?${params}`,
        {
            headers: {
                'Accept': 'application/json',
            },
            signal
        }
    );
}

function fetchSendingCode(email) {
    const request = {email: email};

    return fetch(
        '/api/email-verifications',
        {
            method: 'POST',
            headers: {
                'Accept': 'application/json',
            },
            body: JSON.stringify(request),
        }
    );
}

function fetchEmailCodeVerification(email, code) {
    return fetch(
        '/api/email-verifications/confirmations', {
            method: 'POST',
            headers: {
                'Accept': 'application/json'
            },
            body: JSON.stringify({
                email: email,
                code: code
            })
        }
    );
}

function fetchSignup(request) {
    return fetch(
        '/api/members/signup',
        {
            method: 'POST',
            headers: {
                'Accept': 'application/json',
            },
            body: JSON.stringify(request),
        }
    );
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

    if(field) {
        removeFieldMessage(field);

        ClassUtil.add(
            field.querySelector('.form-input'),
            'form-input--error',
        );
    }
}


/* =================================================
    공통 보조 함수
==================================================*/
function createElement(tagName, options = {}) {
    const element = document.createElement(tagName);

    if(options.className) {
        element.className = options.className;
    }

    if(options.username) {
        element.id = options.username;
    }

    if(options.attributes) {
        Object.entries(options.attributes).forEach(([key, value]) => {
            element.setAttribute(key, value);
        });
    }

    if(options.textContent) {
        element.textContent = options.textContent;
    }

    return element;
}

function setInputState(parent, type) {
    const inputs = parent.querySelectorAll('.form-input');

     inputs.forEach(input => {
         updateInputState(input);
     });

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

function startTimer(during, callback) {
    clearInterval(timerId);

    const timer = document.getElementById('timer');

    timerId = setInterval(() => {
        const minutes = Math.floor(during / 60);
        const seconds = during % 60;

        timer.textContent =
            `${String(minutes).padStart(2, '0')}:`
            + `${String(seconds).padStart(2, '0')}`;

        during--;

        if(during === 0) {
            clearInterval(timerId);
            timerId = null;

            timer.remove();

            callback();
        }
    }, 1000);
}