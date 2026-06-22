async function scanQrCode() {
    const qrInput = document.getElementById('qr-input').value.trim();
    if (!qrInput) {
        showToast('请输入或扫描二维码', 'warning');
        return;
    }
    await lookupByQr(qrInput);
}

async function lookupByQr(code) {
    const f = await request('/forklift/qr/' + code);
    if (!f) {
        showToast('未找到对应叉车', 'error');
        return;
    }

    const container = document.getElementById('qr-result');
    const energyHtml = f.fuelType === 'ELECTRIC'
        ? `电量: ${energyBar(f.batteryLevel)}`
        : `油量: ${energyBar(f.fuelLevel)}`;

    const maintainRemain = f.nextMaintenanceMileageKm && f.totalMileageKm
        ? (parseFloat(f.nextMaintenanceMileageKm) - parseFloat(f.totalMileageKm)).toFixed(1)
        : null;

    container.innerHTML = `
        <div class="card">
            <div class="card-header">
                <h3>${f.vehicleCode} - ${f.model}</h3>
                ${statusBadge(f.workStatus)}
            </div>
            <div class="card-body">
                <div class="detail-info">
                    <div class="di-item"><div class="di-label">制造商</div><div class="di-value">${f.manufacturer || '-'}</div></div>
                    <div class="di-item"><div class="di-label">额定载重</div><div class="di-value">${f.loadCapacityKg}kg</div></div>
                    <div class="di-item"><div class="di-label">动力类型</div><div class="di-value">${f.fuelType === 'ELECTRIC' ? '电动' : '燃油'}</div></div>
                    <div class="di-item"><div class="di-label">当前位置</div><div class="di-value">${f.currentLocation || '未知'}</div></div>
                    <div class="di-item"><div class="di-label">能源状态</div><div class="di-value">${energyHtml}</div></div>
                    <div class="di-item"><div class="di-label">累计里程</div><div class="di-value">${f.totalMileageKm} km</div></div>
                    <div class="di-item"><div class="di-label">累计运行时长</div><div class="di-value">${f.totalRuntimeHours} h</div></div>
                    <div class="di-item"><div class="di-label">距下次保养里程</div>
                        <div class="di-value" style="color:${maintainRemain !== null && maintainRemain < 50 ? 'var(--danger)' : ''}">${maintainRemain !== null ? maintainRemain + ' km' : '-'}</div></div>
                    <div class="di-item"><div class="di-label">上次保养</div><div class="di-value">${f.lastMaintenanceDate || '-'}</div></div>
                    <div class="di-item"><div class="di-label">购入日期</div><div class="di-value">${f.purchaseDate || '-'}</div></div>
                </div>
            </div>
        </div>
    `;
}

document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search);
    const qr = params.get('qr');
    if (qr) {
        document.getElementById('qr-input').value = qr;
        lookupByQr(qr);
    }
});
