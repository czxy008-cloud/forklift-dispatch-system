let taskPage = 1;

async function loadDispatchTasks(status) {
    const data = await request(`/dispatch/page?pageNum=${taskPage}&pageSize=10${status ? '&status=' + status : ''}`);
    if (!data) return;

    const tbody = document.getElementById('task-tbody');
    tbody.innerHTML = '';

    data.records.forEach(t => {
        tbody.innerHTML += `
            <tr>
                <td>${t.taskCode}</td>
                <td>${t.fromLocation}</td>
                <td>${t.toLocation}</td>
                <td>${t.cargoDescription || '-'}</td>
                <td>${t.cargoWeightKg ? t.cargoWeightKg + 'kg' : '-'}</td>
                <td>${priorityBadge(t.priority)}</td>
                <td>${statusBadge(t.status)}</td>
                <td>${formatDate(t.acceptTime)}</td>
                <td>
                    ${t.status === 'PENDING' ? `<button class="btn btn-sm btn-primary" onclick="showAcceptModal(${t.id})">接单</button>` : ''}
                    ${t.status === 'ACCEPTED' ? `<button class="btn btn-sm btn-success" onclick="startTask(${t.id})">开始</button>` : ''}
                    ${t.status === 'IN_PROGRESS' ? `<button class="btn btn-sm btn-success" onclick="completeTask(${t.id})">完成</button>` : ''}
                    ${['PENDING','ACCEPTED','IN_PROGRESS'].includes(t.status) ? `<button class="btn btn-sm btn-outline" onclick="cancelTask(${t.id})">取消</button>` : ''}
                </td>
            </tr>
        `;
    });
}

async function showCreateTaskModal() {
    document.getElementById('task-form').reset();
    openModal('create-task-modal');
}

async function createTask() {
    const dto = {
        fromLocation: document.getElementById('tf-from').value,
        toLocation: document.getElementById('tf-to').value,
        cargoDescription: document.getElementById('tf-cargo').value,
        cargoWeightKg: parseInt(document.getElementById('tf-weight').value) || null,
        priority: document.getElementById('tf-priority').value,
        createBy: 'ADMIN'
    };

    if (!dto.fromLocation || !dto.toLocation) {
        showToast('请填写起始和目标位置', 'warning');
        return;
    }

    const result = await request('/dispatch/create', {
        method: 'POST',
        body: JSON.stringify(dto)
    });

    if (result) {
        showToast('任务创建成功');
        closeModal('create-task-modal');
        loadDispatchTasks();
        showRecommendations(result.recommendedForklifts);
    }
}

function showRecommendations(json) {
    if (!json) return;
    try {
        const list = JSON.parse(json);
        const container = document.getElementById('recommend-result');
        container.innerHTML = '<h4 style="margin-bottom:8px">推荐叉车</h4>';
        list.forEach((r, i) => {
            container.innerHTML += `
                <div style="padding:8px;background:#f8fafc;border-radius:6px;margin-bottom:6px">
                    <strong>推荐${i + 1}:</strong> ${r.vehicleCode || r.forkliftId} | 评分: ${r.score} | ${r.reason}
                </div>
            `;
        });
    } catch (e) {}
}

async function showAcceptModal(taskId) {
    const drivers = await request('/driver/available');
    const forklifts = await request('/forklift/list?workStatus=IDLE');

    if (!drivers || !forklifts) return;

    const driverSel = document.getElementById('accept-driver');
    const forkliftSel = document.getElementById('accept-forklift');
    driverSel.innerHTML = drivers.map(d => `<option value="${d.id}">${d.name} (${d.employeeCode})</option>`).join('');
    forkliftSel.innerHTML = forklifts.map(f => `<option value="${f.id}">${f.vehicleCode} - ${f.model} (${f.loadCapacityKg}kg)</option>`).join('');

    document.getElementById('accept-task-id').value = taskId;
    openModal('accept-modal');
}

async function acceptTask() {
    const taskId = document.getElementById('accept-task-id').value;
    const driverId = document.getElementById('accept-driver').value;
    const forkliftId = document.getElementById('accept-forklift').value;

    const result = await request(`/dispatch/${taskId}/accept?driverId=${driverId}&forkliftId=${forkliftId}`, {
        method: 'PUT'
    });

    if (result !== null) {
        showToast('接单成功');
        closeModal('accept-modal');
        loadDispatchTasks();
    }
}

async function startTask(id) {
    const result = await request(`/dispatch/${id}/start`, { method: 'PUT' });
    if (result !== null) {
        showToast('任务已开始');
        loadDispatchTasks();
    }
}

async function completeTask(id) {
    const result = await request(`/dispatch/${id}/complete`, { method: 'PUT' });
    if (result !== null) {
        showToast('任务已完成');
        loadDispatchTasks();
    }
}

async function cancelTask(id) {
    if (!confirm('确定取消此任务?')) return;
    const result = await request(`/dispatch/${id}/cancel`, { method: 'PUT' });
    if (result !== null) {
        showToast('任务已取消');
        loadDispatchTasks();
    }
}

function filterTasks() {
    taskPage = 1;
    const status = document.getElementById('task-status-filter').value;
    loadDispatchTasks(status);
}
