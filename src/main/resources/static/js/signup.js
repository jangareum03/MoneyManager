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
        username: document.getElementById('username')
    };
}


/* =================================================
    이벤트 등록
==================================================*/
function initEvent() {
    document.addEventListener("click", onClick);
    document.addEventListener('input', onInput);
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


/* =================================================
    이벤트 분기
==================================================*/
function handleButtonClick(button) {
    const action = button.dataset.action;

    if(action === 'username-duplication') {
        handleUsernameDuplication();
    }
}

function handleInputChange(input) {
    if(input === signupElements.username) {
        handleUsernameInput();
        removeFieldMessage(input.parentElement);
    }
}

//아이디 입력값 변경
function handleUsernameInput() {
    lastUsername = null;
    canSubmit.id = false;

    cancelUsernameRequest();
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
    화면 랜더링
==================================================*/
function renderFieldMessage(parent, text, type="error") {
    MessageUI.render(parent, text, type);

    setInputState(parent, type);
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
function setInputState(field, type) {
    const inputs = field.querySelectorAll('.form-input');

    inputs.forEach(input => {
        ClassUtil.remove(input, 'form-input--error');
        ClassUtil.remove(input, 'form-input--success');

        ClassUtil.add(input, `form-input--${type}`);
    });
}

function clearInputState(parent) {
    const inputs = parent.querySelectorAll('.form__input');

    inputs.forEach(input => {
        ClassUtil.remove(input, 'form__input--error');
        ClassUtil.remove(input, 'form__input--success');
    });
}