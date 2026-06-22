let orderPage = 1;

async function loadMaintenanceOrders(status) {
    const data = await request(`/maintenance/page?pageNum=${orderPage}&pageSize=10${status ? '&status=' + status : ''}`);
    if (!data) return;

    const tbody = document.getElementById('order-tbody');
    tbody.innerHTML = '';

    data.records.forEach(o => {
        const hasBeforePhotos = o.beforePhotos && o.beforePhotos !== '[]';
        const hasAfterPhotos = o.afterPhotos && o.afterPhotos !== '[]';
        const hasParts = o.replacedParts && o.replacedParts !== '[]';

        tbody.innerHTML += `
            <tr>
                <td>${o.orderCode}</td>
                <td>${o.forkliftId}</td>
                <td>${o.maintenanceType === 'SCHEDULED' ? '定期保养' : o.maintenanceType === 'REPAIR' ? '临时维修' : '紧急抢修'}</td>
                <td>${o.triggerReason === 'MILEAGE' ? '里程触发' : o.triggerReason === 'RUNTIME' ? '运行时长触发' : o.triggerReason === 'MANUAL' ? '人工上报' : '紧急故障'}</td>
                <td>${statusBadge(o.status)}</td>
                <td>${hasBeforePhotos ? '✅' : '❌'}</td>
                <td>${hasAfterPhotos ? '✅' : '❌'}</td>
                <td>${hasParts ? '✅' : '❌'}</td>
                <td>${formatDate(o.completeTime)}</td>
                <td>
                    ${o.status === 'PENDING' ? `<button class="btn btn-sm btn-primary" onclick="startOrder(${o.id})">开始</button>` : ''}
                    ${['IN_PROGRESS', 'PENDING_REVIEW'].includes(o.status) ? `<button class="btn btn-sm btn-success" onclick="showCompleteModal(${o.id})">结单</button>` : ''}
                    <button class="btn btn-sm btn-outline" onclick="showOrderDetail(${o.id})">详情</button>
                </td>
            </tr>
        `;
    });
}

async function startOrder(id) {
    const result = await request(`/maintenance/${id}/start`, { method: 'PUT' });
    if (result !== null) {
        showToast('工单已开始');
        loadMaintenanceOrders();
    }
}

function showCompleteModal(orderId) {
    document.getElementById('complete-form').reset();
    document.getElementById('complete-order-id').value = orderId;
    openModal('complete-modal');
}

async function completeOrder() {
    const dto = {
        orderId: parseInt(document.getElementById('complete-order-id').value),
        afterPhotos: document.getElementById('cf-after-photos').value,
        replacedParts: document.getElementById('cf-parts').value,
        cost: parseFloat(document.getElementById('cf-cost').value) || null,
        maintenancePerson: document.getElementById('cf-person').value
    };

    if (!dto.afterPhotos || dto.afterPhotos.trim() === '' || dto.afterPhotos === '[]') {
        showToast('维修后照片为必填项，否则无法结单', 'warning');
        return;
    }
    if (!dto.replacedParts || dto.replacedParts.trim() === '' || dto.replacedParts === '[]') {
        showToast('更换配件清单为必填项，否则无法结单', 'warning');
        return;
    }

    const result = await request('/maintenance/complete', {
        method: 'PUT',
        body: JSON.stringify(dto)
    });

    if (result !== null) {
        showToast('工单已结单');
        closeModal('complete-modal');
        loadMaintenanceOrders();
    }
}

async function showOrderDetail(id) {
    const o = await request('/maintenance/' + id);
    if (!o) return;

    const beforePhotos = o.beforePhotos ? JSON.parse(o.beforePhotos) : [];
    const afterPhotos = o.afterPhotos ? JSON.parse(o.afterPhotos) : [];
    const parts = o.replacedParts ? JSON.parse(o.replacedParts) : [];

    document.getElementById('order-detail-content').innerHTML = `
        <div class="detail-info">
            <div class="di-item"><div class="di-label">工单编号</div><div class="di-value">${o.orderCode}</div></div>
            <div class="di-item"><div class="di-label">叉车ID</div><div class="di-value">${o.forkliftId}</div></div>
            <div class="di-item"><div class="di-label">保养类型</div><div class="di-value">${o.maintenanceType === 'SCHEDULED' ? '定期保养' : o.maintenanceType === 'REPAIR' ? '临时维修' : '紧急抢修'}</div></div>
            <div class="di-item"><div class="di-label">触发原因</div><div class="di-value">${o.triggerReason}</div></div>
            <div class="di-item"><div class="di-label">触发时里程</div><div class="di-value">${o.triggerMileageKm || '-'} km</div></div>
            <div class="di-item"><div class="di-label">触发时运行时长</div><div class="di-value">${o.triggerRuntimeHours || '-'} h</div></div>
            <div class="di-item"><div class="di-label">状态</div><div class="di-value">${statusBadge(o.status)}</div></div>
            <div class="di-item"><div class="di-label">维保人员</div><div class="di-value">${o.maintenancePerson || '-'}</div></div>
            <div class="di-item"><div class="di-label">费用</div><div class="di-value">${o.cost ? '¥' + o.cost : '-'}</div></div>
            <div class="di-item"><div class="di-label">下次保养里程</div><div class="di-value">${o.nextMaintenanceMileageKm || '-'} km</div></div>
            <div class="di-item"><div class="di-label">下次保养运行时长</div><div class="di-value">${o.nextMaintenanceHours || '-'} h</div></div>
            <div class="di-item"><div class="di-label">完成时间</div><div class="di-value">${formatDate(o.completeTime)}</div></div>
        </div>
        <div style="margin-top:16px">
            <h4 style="margin-bottom:8px">问题描述</h4>
            <p style="font-size:14px;color:var(--text-secondary)">${o.description || '-'}</p>
        </div>
        <div style="margin-top:16px">
            <h4 style="margin-bottom:8px">维修前照片</h4>
            <div style="display:flex;gap:8px;flex-wrap:wrap">${beforePhotos.map(p => `<span class="recommend-tag">${p.name || p.url}</span>`).join('') || '<span style="color:var(--text-secondary)">暂无</span>'}</div>
        </div>
        <div style="margin-top:16px">
            <h4 style="margin-bottom:8px">维修后照片</h4>
            <div style="display:flex;gap:8px;flex-wrap:wrap">${afterPhotos.map(p => `<span class="recommend-tag">${p.name || p.url}</span>`).join('') || '<span style="color:var(--text-secondary)">暂无</span>'}</div>
        </div>
        <div style="margin-top:16px">
            <h4 style="margin-bottom:8px">更换配件清单</h4>
            <div style="display:flex;gap:8px;flex-wrap:wrap">${parts.map(p => `<span class="recommend-tag">${p.name} ×${p.quantity} ${p.spec || ''}</span>`).join('') || '<span style="color:var(--text-secondary)">暂无</span>'}</div>
        </div>
    `;
    openModal('order-detail-modal');
}

function filterOrders() {
    orderPage = 1;
    const status = document.getElementById('order-status-filter').value;
    loadMaintenanceOrders(status);
}
