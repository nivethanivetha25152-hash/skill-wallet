
// ==================== GLOBAL VARIABLES ====================

let currentUserId = Number(localStorage.getItem('swUserId')) || null;
let activeRequestId = null;
let pendingVerificationEmail = null;

const $ = id => document.getElementById(id);


// ==================== TOAST ====================

function toast(msg) {
    const toastBox = $('toast');

    if (!toastBox) {
        alert(msg);
        return;
    }

    toastBox.textContent = msg;
    toastBox.style.display = 'block';

    setTimeout(() => {
        toastBox.style.display = 'none';
    }, 2600);
}


// ==================== API ====================

async function api(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        credentials: 'same-origin',
        headers: {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        }
    });

    let data = {};

    try {
        data = await response.json();
    } catch (e) {
        data = {};
    }

    if (!response.ok) {
        throw new Error(
            data.message ||
            data.error ||
            'Something went wrong'
        );
    }

    return data;
}


// ==================== AUTH ====================

function showAuth() {
    $('auth').classList.remove('hidden');
    $('auth').scrollIntoView({ behavior: 'smooth' });
}

function hideAuth() {
    $('auth').classList.add('hidden');
}

function renderAccount(name) {
    $('account').innerHTML = `
        <span>Hi, ${esc(name || 'User')}</span>
        <button class="logout-btn" onclick="logout()">Logout</button>
    `;
}

function setUser(user) {
    currentUserId = Number(user.id);

    localStorage.setItem('swUserId', String(user.id));

    renderAccount(user.name);
    hideAuth();

    loadSkills();
    loadRequests();
    loadWallet();
    loadNotifications();

    toast('Welcome to Skill Wallet!');
}


// ==================== REGISTRATION ====================

async function register() {
    try {
        const name = $('regName').value.trim();
        const email = $('regEmail').value.trim();
        const password = $('regPassword').value;

        if (!name || !email || !password) {
            toast('Please fill all registration fields.');
            return;
        }

        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            toast('Please enter a valid email address.');
            return;
        }

        if (password.length < 8) {
            toast('Password must contain at least 8 characters.');
            return;
        }

        const result = await api('/api/auth/register', {
            method: 'POST',
            body: JSON.stringify({
                name,
                email,
                password
            })
        });

        pendingVerificationEmail = result.email;

        const oldBox = $('otpVerificationBox');

        if (oldBox) oldBox.remove();

        $('auth').insertAdjacentHTML('beforeend', `
            <div id="otpVerificationBox" class="request">

                <h3>Verify Your Email</h3>

                <p>${esc(result.message)}</p>

                <p>
                    OTP sent to:
                    <b>${esc(result.email)}</b>
                </p>

                <input
                    type="text"
                    id="otpInput"
                    placeholder="Enter 6-digit OTP"
                    maxlength="6"
                    inputmode="numeric"
                    autocomplete="one-time-code"
                >

                <button onclick="verifyOtp()">
                    Verify Email
                </button>

                <button class="light" onclick="resendOtp()">
                    Resend OTP
                </button>

            </div>
        `);

        toast('OTP sent! Please check your email.');

    } catch (error) {
        toast(error.message);
    }
}


// ==================== OTP VERIFICATION ====================

async function verifyOtp() {
    try {
        if (!pendingVerificationEmail) {
            toast('Please register first.');
            return;
        }

        const otp = $('otpInput').value.trim();

        if (!/^\d{6}$/.test(otp)) {
            toast('Please enter a valid 6-digit OTP.');
            return;
        }

        const result = await api('/api/auth/verify-otp', {
            method: 'POST',
            body: JSON.stringify({
                email: pendingVerificationEmail,
                otp
            })
        });

        if (result.success) {
            $('otpVerificationBox').remove();

            $('loginEmail').value = result.email;
            $('loginPassword').value = '';

            pendingVerificationEmail = null;

            toast('Email verified successfully! Please login.');
        }

    } catch (error) {
        toast(error.message);
    }
}


// ==================== RESEND OTP ====================

async function resendOtp() {
    try {
        if (!pendingVerificationEmail) {
            toast('Please register again.');
            return;
        }

        const name = $('regName').value.trim();
        const password = $('regPassword').value;

        if (!name || !password) {
            toast('Please enter registration details again.');
            return;
        }

        const result = await api('/api/auth/register', {
            method: 'POST',
            body: JSON.stringify({
                name,
                email: pendingVerificationEmail,
                password
            })
        });

        toast(result.message || 'New OTP sent.');

    } catch (error) {
        toast(error.message);
    }
}


// ==================== LOGIN ====================

async function login() {
    try {
        const email = $('loginEmail').value.trim();
        const password = $('loginPassword').value;

        if (!email || !password) {
            toast('Please enter email and password.');
            return;
        }

        // Clear old Google authentication session.
        // This version assumes Spring Security logout is configured
        // to accept POST /logout without a CSRF token.
        const logoutResponse = await fetch('/logout', {
            method: 'POST',
            credentials: 'same-origin'
        });

        if (!logoutResponse.ok) {
            throw new Error('Could not clear the previous login session.');
        }

        // Login using the entered email and password.
        const user = await api('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify({
                email,
                password
            })
        });

        setUser(user);

    } catch (error) {
        toast(error.message);
    }
}


// ==================== LOGOUT ====================

async function logout() {
    try {
        await fetch('/logout', {
            method: 'POST',
            credentials: 'same-origin'
        });
    } catch (error) {
        console.log(error);
    }

    localStorage.removeItem('swUserId');

    currentUserId = null;
    activeRequestId = null;
    pendingVerificationEmail = null;

    $('account').innerHTML = `
        <button onclick="showAuth()">Login</button>
    `;

    $('requestsList').innerHTML = '';
    $('notifications').innerHTML = '';
    $('points').textContent = '10';

    closeChat();

    toast('Logged out successfully!');
}


// ==================== SKILLS ====================

async function loadSkills() {
    try {
        const q = $('search')?.value || '';

        const items = await api(
            '/api/skills' +
            (q ? '?q=' + encodeURIComponent(q) : '')
        );

        $('skills').innerHTML = items.map(skill => `
            <article class="skill-card">

                <span class="tag">
                    ${esc(skill.category || 'Other')}
                    ·
                    ${esc(skill.level || 'Beginner')}
                </span>

                <h3>${esc(skill.title)}</h3>

                <p>
                    ${esc(skill.description || 'No description added yet.')}
                </p>

                <div class="card-foot">

                    <span>
                        By ${esc(skill.teacher?.name || 'Skill Wallet member')}
                    </span>

                    <button onclick="requestSkill(${skill.id})">
                        Request to learn
                    </button>

                </div>

            </article>
        `).join('') ||
        '<p>No skills found. Be the first to publish one!</p>';

    } catch (error) {
        toast(error.message);
    }
}


// ==================== ADD SKILL ====================

async function addSkill() {
    if (!currentUserId) {
        showAuth();
        return;
    }

    try {
        await api('/api/skills', {
            method: 'POST',
            body: JSON.stringify({
                teacherId: currentUserId,
                title: $('skillTitle').value,
                category: $('skillCategory').value,
                level: $('skillLevel').value,
                description: $('skillDescription').value
            })
        });

        toast('Skill published!');

        $('skillTitle').value = '';
        $('skillDescription').value = '';

        await loadSkills();

    } catch (error) {
        toast(error.message);
    }
}


// ==================== REQUEST SKILL ====================

async function requestSkill(skillId) {
    if (!currentUserId) {
        showAuth();
        return;
    }

    try {
        await api('/api/requests', {
            method: 'POST',
            body: JSON.stringify({
                learnerId: currentUserId,
                skillId,
                note: 'I would like to learn this skill. Please share the learning process and available timings.'
            })
        });

        toast('Learning request sent!');

        await loadRequests();

    } catch (error) {
        toast(error.message);
    }
}


// ==================== LOAD REQUESTS ====================

async function loadRequests() {
    if (!currentUserId) return;

    try {
        const requests = await api(
            '/api/requests/user/' + currentUserId
        );

        const requestCards = await Promise.all(
            requests.map(async request => {

                const teacher =
                    Number(request.teacher?.id) === Number(currentUserId);

                const other = teacher
                    ? request.learner
                    : request.teacher;

                let sessions = [];

                if (request.status === 'ACCEPTED') {
                    try {
                        sessions = await api(
                            '/api/sessions/request/' + request.id
                        );
                    } catch (error) {
                        console.log(error);
                    }
                }

                const sessionHTML = sessions.map(session => {

                    let meetingLink = '';

                    try {
                        const url = new URL(session.meetingLink || '');

                        if (
                            url.protocol === 'https:' ||
                            url.protocol === 'http:'
                        ) {
                            meetingLink = url.href;
                        }
                    } catch (error) {
                        meetingLink = '';
                    }

                    const meetingDate = session.scheduledAt
                        ? new Date(session.scheduledAt)
                        : null;

                    const validDate =
                        meetingDate &&
                        !isNaN(meetingDate.getTime());

                    const completed =
                        validDate &&
                        meetingDate <= new Date();

                    return `
                        <div class="session-card">

                            <h4>📅 Learning Session</h4>

                            <p>
                                <b>Date & Time:</b>
                                ${validDate
                                    ? esc(meetingDate.toLocaleString())
                                    : 'Date not available'}
                            </p>

                            <p>
                                <b>Status:</b>
                                ${completed
                                    ? 'COMPLETED'
                                    : esc(session.status || 'SCHEDULED')}
                            </p>

                            ${
                                completed
                                    ? `<p class="hint">✓ Meeting Completed</p>`
                                    : meetingLink
                                        ? `
                                            <a
                                                class="join-btn"
                                                href="${esc(meetingLink)}"
                                                target="_blank"
                                                rel="noopener noreferrer"
                                            >
                                                🎥 Join Meeting
                                            </a>
                                        `
                                        : `<p class="hint">Meeting link not added yet.</p>`
                            }

                        </div>
                    `;
                }).join('');

                return `
                    <div class="request">

                        <div>
                            <b>
                                ${esc(request.skill?.title || 'Skill request')}
                                ·
                                ${teacher ? 'Learner: ' : 'Teacher: '}
                                ${esc(other?.name || 'User')}
                            </b>

                            <p>
                                ${esc(request.note || '')}
                                · Status:
                                <b>${esc(request.status)}</b>
                            </p>

                            ${sessionHTML}
                        </div>

                        <div class="actions">

                            ${
                                teacher && request.status === 'PENDING'
                                    ? `
                                        <button
                                            onclick="updateRequest(${request.id}, 'ACCEPTED')"
                                        >
                                            Accept
                                        </button>

                                        <button
                                            class="light"
                                            onclick="updateRequest(${request.id}, 'REJECTED')"
                                        >
                                            Decline
                                        </button>
                                    `
                                    : ''
                            }

                            ${
                                request.status === 'ACCEPTED'
                                    ? `
                                        <button onclick="openChat(${request.id})">
                                            Open personal chat
                                        </button>

                                        <button
                                            class="light"
                                            onclick="bookSession(${request.id})"
                                        >
                                            Book session
                                        </button>
                                    `
                                    : ''
                            }

                        </div>

                    </div>
                `;
            })
        );

        $('requestsList').innerHTML =
            requestCards.join('') ||
            '<p class="hint">Your requests and accepted learning connections will appear here.</p>';

    } catch (error) {
        toast(error.message);
    }
}


// ==================== UPDATE REQUEST ====================

async function updateRequest(id, status) {
    try {
        await api(`/api/requests/${id}/${status}`, {
            method: 'PUT'
        });

        toast('Request ' + status.toLowerCase());

        await loadRequests();
        await loadNotifications();

    } catch (error) {
        toast(error.message);
    }
}


// ==================== SESSION BOOKING ====================

async function bookSession(id) {
    const when = prompt(
        'Enter session date and time (YYYY-MM-DDTHH:MM)\nExample: 2027-01-05T18:30'
    );

    if (!when) return;

    const selectedDate = new Date(when);

    if (isNaN(selectedDate.getTime()) || selectedDate <= new Date()) {
        toast('Please select a valid future date and time.');
        return;
    }

    const link = prompt(
        'Paste your Google Meet / Zoom meeting link.'
    ) || '';

    if (link.trim()) {
        try {
            const parsedLink = new URL(link.trim());

            if (
                parsedLink.protocol !== 'https:' &&
                parsedLink.protocol !== 'http:'
            ) {
                toast('Please enter a valid meeting link.');
                return;
            }
        } catch (error) {
            toast('Please enter a valid meeting link.');
            return;
        }
    }

    try {
        await api('/api/sessions', {
            method: 'POST',
            body: JSON.stringify({
                requestId: id,
                scheduledAt: when,
                meetingLink: link.trim()
            })
        });

        toast('Session booked successfully!');

        await loadRequests();

    } catch (error) {
        toast(error.message);
    }
}


// ==================== CHAT ====================

async function openChat(id) {
    activeRequestId = id;

    $('chatModal').classList.remove('hidden');

    await loadMessages();
}

function closeChat() {
    if ($('chatModal')) {
        $('chatModal').classList.add('hidden');
    }
}

async function loadMessages() {
    try {
        const messages = await api(
            '/api/chat/' + activeRequestId
        );

        $('chatMessages').innerHTML = messages.map(message => `
            <div class="bubble ${
                Number(message.sender?.id) === Number(currentUserId)
                    ? 'mine'
                    : ''
            }">

                ${esc(message.message)}

                <small>
                    ${esc(message.sender?.name || 'User')}
                </small>

            </div>
        `).join('') ||
        '<p class="hint">Say hello! Ask about topics, timings or resources.</p>';

        $('chatMessages').scrollTop =
            $('chatMessages').scrollHeight;

    } catch (error) {
        toast(error.message);
    }
}

async function sendMessage() {
    const message = $('chatInput').value.trim();

    if (!message) return;

    if (!currentUserId || !activeRequestId) {
        toast('Please login and open a chat first.');
        return;
    }

    try {
        await api('/api/chat/' + activeRequestId, {
            method: 'POST',
            body: JSON.stringify({
                senderId: currentUserId,
                message
            })
        });

        $('chatInput').value = '';

        await loadMessages();

    } catch (error) {
        toast(error.message);
    }
}


// ==================== WALLET ====================

async function loadWallet() {
    if (!currentUserId) return;

    try {
        const wallet = await api(
            '/api/wallet/' + currentUserId
        );

        $('points').textContent = wallet.points;

    } catch (error) {
        console.log(error);
    }
}


// ==================== PROFILE ====================

async function saveProfile() {
    if (!currentUserId) {
        showAuth();
        return;
    }

    try {
        await api('/api/users/' + currentUserId, {
            method: 'PUT',
            body: JSON.stringify({
                bio: $('profileBio').value,
                skillsToTeach: $('teachSkills').value,
                skillsToLearn: $('learnSkills').value
            })
        });

        toast('Profile saved');

    } catch (error) {
        toast(error.message);
    }
}


// ==================== NOTIFICATIONS ====================

async function loadNotifications() {
    if (!currentUserId) return;

    try {
        const notifications = await api(
            '/api/notifications/' + currentUserId
        );

        $('notifications').innerHTML =
            notifications.map(notification => `
                <div class="request">

                    <span>${esc(notification.message)}</span>

                    <small>
                        ${
                            notification.createdAt
                                ? esc(new Date(notification.createdAt).toLocaleString())
                                : ''
                        }
                    </small>

                </div>
            `).join('') ||
            '<p class="hint">You are all caught up.</p>';

    } catch (error) {
        console.log('Notification error:', error);
    }
}


// ==================== HTML ESCAPE ====================

function esc(value) {
    return String(value ?? '').replace(
        /[&<>"']/g,
        character => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#39;'
        }[character])
    );
}


// ==================== INITIAL LOGIN CHECK ====================

async function initializeApp() {

    try {
        // Check whether Google login session exists.
        const me = await api('/api/me');

        if (me.authenticated) {

            currentUserId = Number(me.id);

            localStorage.setItem(
                'swUserId',
                String(me.id)
            );

            renderAccount(me.name);

            hideAuth();

            await loadSkills();
            await loadRequests();
            await loadWallet();
            await loadNotifications();

            return;
        }

    } catch (error) {
        console.log('Google login check:', error.message);
    }

    // If no Google session, use saved email-login user.
    if (currentUserId) {

        try {
            const user = await api(
                '/api/users/' + currentUserId
            );

            renderAccount(user.name);

            hideAuth();

            await loadSkills();
            await loadRequests();
            await loadWallet();
            await loadNotifications();

        } catch (error) {

            localStorage.removeItem('swUserId');

            currentUserId = null;

            $('account').innerHTML = `
                <button onclick="showAuth()">Login</button>
            `;
        }

    } else {

        $('account').innerHTML = `
            <button onclick="showAuth()">Login</button>
        `;
    }
}


// ==================== START APPLICATION ====================

initializeApp();
loadSkills();
