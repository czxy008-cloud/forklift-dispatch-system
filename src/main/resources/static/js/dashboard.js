async function loadDashboard() {
    const stats = await request('/forklift/dashboard/stats');
    if (!stats) return;

    document.getElementById('stat-total').textContent = stats.totalForklifts;
    document.getElementById('stat-idle').textContent = stats.idleCount;
    document.getElementById('stat-working').textContent = stats.workingCount;
    document.getElementById('stat-maintenance').textContent = stats.maintenanceCount;
    document.getElementById('stat-pending-tasks').textContent = stats.pendingTasks;
    document.getElementById('stat-pending-orders').textContent = stats.pendingMaintenanceOrders;
    document.getElementById('stat-low-energy').textContent = stats.lowBatteryCount + stats.lowFuelCount;
    document.getElementById('stat-overdue').textContent = stats.maintenanceOverdueCount;
}

async function loadForkliftBoard() {
    const list = await request('/forklift/list');
    if (!list) return;

    const grid = document.getElementById('forklift-board');
    grid.innerHTML = '';

    list.forEach(f => {
        const statusCls = f.workStatus === 'IDLE' ? 'status-idle' :
                          f.workStatus === 'WORKING' ? 'status-working' : 'status-maintenance';

        const energyHtml = f.fuelType === 'ELECTRIC'
            ? `<span>🔋 ${energyBar(f.batteryLevel)}</span>`
            : `<span>⛽ ${energyBar(f.fuelLevel)}</span>`;

        const maintainWarn = (f.nextMaintenanceMileageKm && f.totalMileageKm &&
            parseFloat(f.nextMaintenanceMileageKm) - parseFloat(f.totalMileageKm) < 50)
            ? '<span style="color:var(--danger)">⚠ 即将保养</span>' : '';

        grid.innerHTML += `
            <div class="forklift-card ${statusCls}" onclick="showForkliftDetail(${f.id})">
                <div class="fc-header">
                    <span class="fc-code">${f.vehicleCode}</span>
                    ${statusBadge(f.workStatus)}
                </div>
                <div class="fc-model">${f.model} | ${f.loadCapacityKg}kg | ${f.fuelType === 'ELECTRIC' ? '电动' : '燃油'}</div>
                <div class="fc-info">
                    <span>📍 ${f.currentLocation || '未知'}</span>
                    ${energyHtml}
                    <span>📏 ${f.totalMileageKm}km</span>
                    <span>⏱ ${f.totalRuntimeHours}h</span>
                    ${maintainWarn}
                </div>
            </div>
        `;
    });
}

async function showForkliftDetail(id) {
    const f = await request('/forklift/' + id);
    if (!f) return;

    document.getElementById('detail-content').innerHTML = `
        <div class="detail-info">
            <div class="di-item"><div class="di-label">车辆编号</div><div class="di-value">${f.vehicleCode}</div></div>
            <div class="di-item"><div class="di-label">车型</div><div class="di-value">${f.model}</div></div>
            <div class="di-item"><div class="di-label">制造商</div><div class="di-value">${f.manufacturer || '-'}</div></div>
            <div class="di-item"><div class="di-label">额定载重</div><div class="di-value">${f.loadCapacityKg}kg</div></div>
            <div class="di-item"><div class="di-label">动力类型</div><div class="di-value">${f.fuelType === 'ELECTRIC' ? '电动' : '燃油'}</div></div>
            <div class="di-item"><div class="di-label">工作状态</div><div class="di-value">${statusBadge(f.workStatus)}</div></div>
            <div class="di-item"><div class="di-label">当前位置</div><div class="di-value">${f.currentLocation || '未知'}</div></div>
            <div class="di-item"><div class="di-label">${f.fuelType === 'ELECTRIC' ? '电量' : '油量'}</div>
                <div class="di-value">${f.fuelType === 'ELECTRIC' ? energyBar(f.batteryLevel) : energyBar(f.fuelLevel)}</div></div>
            <div class="di-item"><div class="di-label">累计里程</div><div class="di-value">${f.totalMileageKm} km</div></div>
            <div class="di-item"><div class="di-label">累计运行时长</div><div class="di-value">${f.totalRuntimeHours} h</div></div>
            <div class="di-item"><div class="di-label">下次保养里程</div><div class="di-value" style="color:${getMaintColor(f)}">${f.nextMaintenanceMileageKm || '-'} km</div></div>
            <div class="di-item"><div class="di-label">下次保养运行时长</div><div class="di-value">${f.nextMaintenanceHours || '-'} h</div></div>
            <div class="di-item"><div class="di-label">上次保养日期</div><div class="di-value">${f.lastMaintenanceDate || '-'}</div></div>
            <div class="di-item"><div class="di-label">二维码标识</div><div class="di-value">${f.qrCode || '-'}</div></div>
        </div>
    `;
    openModal('detail-modal');
}

function getMaintColor(f) {
    if (!f.nextMaintenanceMileageKm || !f.totalMileageKm) return '';
    const remain = parseFloat(f.nextMaintenanceMileageKm) - parseFloat(f.totalMileageKm);
    if (remain < 0) return 'var(--danger)';
    if (remain < 50) return 'var(--warning)';
    return '';
}
