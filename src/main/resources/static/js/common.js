const API = '/api';

async function request(url, options = {}) {
    try {
        const resp = await fetch(API + url, {
            headers: { 'Content-Type': 'application/json' },
            ...options
        });
        const data = await resp.json();
        if (data.code !== 200) {
            showToast(data.message || '请求失败', 'error');
            return null;
        }
        return data.data;
    } catch (e) {
        showToast('网络请求异常: ' + e.message, 'error');
        return null;
    }
}

function showToast(msg, type = 'success') {
    const el = document.createElement('div');
    el.className = 'toast ' + type;
    el.textContent = msg;
    document.body.appendChild(el);
    setTimeout(() => el.remove(), 3000);
}

function statusBadge(status) {
    const map = {
        'IDLE': ['空闲', 'badge-idle'],
        'WORKING': ['作业中', 'badge-working'],
        'MAINTENANCE': ['维修中', 'badge-maintenance'],
        'PENDING': ['待接单', 'badge-pending'],
        'ACCEPTED': ['已接单', 'badge-accepted'],
        'IN_PROGRESS': ['进行中', 'badge-in-progress'],
        'COMPLETED': ['已完成', 'badge-completed'],
        'CANCELLED': ['已取消', 'badge-cancelled'],
        'PENDING_REVIEW': ['待审核', 'badge-pending'],
    };
    const [label, cls] = map[status] || [status, ''];
    return `<span class="badge ${cls}">${label}</span>`;
}

function priorityBadge(priority) {
    if (priority === 'URGENT') return '<span class="badge badge-urgent">紧急</span>';
    return '<span class="badge badge-normal">普通</span>';
}

function energyBar(level, type) {
    if (level == null) return '-';
    const cls = level > 60 ? 'high' : level > 30 ? 'medium' : 'low';
    return `<span class="energy-bar"><span class="energy-bar-fill ${cls}" style="width:${level}%"></span></span>${level}%`;
}

function formatDate(dt) {
    if (!dt) return '-';
    return dt.replace('T', ' ').substring(0, 16);
}

function openModal(id) {
    document.getElementById(id).classList.add('show');
}

function closeModal(id) {
    document.getElementById(id).classList.remove('show');
}
