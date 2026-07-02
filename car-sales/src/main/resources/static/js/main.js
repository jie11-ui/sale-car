// ==========================================
// MOTORHAUS 汽车销售平台 - 前端主逻辑
// ==========================================

const API_BASE = 'http://localhost:8080/api';

let allVehicles = [];
let currentBrandId = null;

// ---- 品牌数据（后端动态加载） ----
let BRANDS = [];  // 从 /api/brands 加载后缓存于此

// 从后端加载品牌列表，加载完成后渲染指定分类
function loadBrands(initialRegion) {
    const grid = document.getElementById('brandsGrid');
    grid.innerHTML = '<p class="loading-tip">加载中...</p>';

    fetch(API_BASE + '/brands')
        .then(r => r.json())
        .then(result => {
            if (result.code === 200) {
                // 将后端字段映射为前端所需格式
                BRANDS = result.data.map(b => ({
                    id:        b.id,
                    name:      b.name,
                    nameZh:    b.nameZh,
                    logo:      b.logoUrl || '',
                    origin:    b.country,
                    region:    b.region,
                    founded:   b.founded,
                    models:    b.vehicleCount || 0,
                    priceFrom: b.priceFrom != null ? b.priceFrom : 0,
                    desc:      b.description,
                }));
                renderBrands(initialRegion || 'all');
            } else {
                grid.innerHTML = '<p class="loading-tip">品牌数据加载失败，请刷新重试</p>';
            }
        })
        .catch(() => {
            grid.innerHTML = '<p class="loading-tip">网络异常，请检查后端是否启动</p>';
        });
}

// ---- 页面初始化 ----
document.addEventListener('DOMContentLoaded', function () {
    initHeroSwiper();
    initNavbarScroll();
    loadVehicles();
    loadVehicleOptions();
    initScrollAnimation();
    loadBrands('all');  // 从后端加载品牌数据
});

// ---- Hero 轮播图----
function initHeroSwiper() {
    const SLIDE_DURATION = 6000;

    const swiper = new Swiper('#heroSwiper', {
        loop: true,
        speed: 900,
        effect: 'fade',
        fadeEffect: { crossFade: true },
        autoplay: {
            delay: SLIDE_DURATION,
            disableOnInteraction: false,
        },
        pagination: {
            el: '.swiper-pagination',
            clickable: true,
        },
        navigation: {
            prevEl: '.hero-prev',
            nextEl: '.hero-next',
        },
    });

    // 进度条动画（由 Swiper autoplayTimeLeft 驱动）
    const bar = document.getElementById('progressBar');
    swiper.on('slideChange', () => { if (bar) bar.style.width = '0%'; });
    swiper.on('autoplayTimeLeft', (s, time, progress) => {
        if (bar) bar.style.width = ((1 - progress) * 100) + '%';
    });
}

// ---- 导航栏滚动变色 ----
function initNavbarScroll() {
    const navbar = document.getElementById('navbar');
    window.addEventListener('scroll', () => {
        if (window.scrollY > 80) {
            navbar.classList.add('scrolled');
        } else {
            navbar.classList.remove('scrolled');
        }
    });
}

// ---- 品牌专区渲染 ----
function renderBrands(region) {
    const grid = document.getElementById('brandsGrid');
    const filtered = region === 'all' ? BRANDS : BRANDS.filter(b => b.region === region);

    grid.innerHTML = filtered.map(brand => `
        <div class="brand-card fade-up" onclick="location.href='vehicles.html?brandId=${brand.id}'">
            <div class="brand-logo-wrap">
            ${brand.logo ? `<img src="${brand.logo}" alt="${brand.name}" onerror="this.style.display='none'">` : `<span style="font-size:2rem">🚗</span>`}
            </div>
            <div style="text-align:center">
                <div class="brand-card-name">${brand.name}</div>
                <div class="brand-card-name-zh">${brand.nameZh}</div>
            </div>
            <span class="brand-card-origin">${brand.origin}</span>
            <div class="brand-card-models">
                在售 <strong>${brand.models}</strong> 款车型 &nbsp;·&nbsp; 起售 <strong>${brand.priceFrom}</strong> 万
            </div>
        </div>
    `).join('');

    initScrollAnimation();
}

function switchBrandTab(btn, region) {
    document.querySelectorAll('.brand-tab').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    renderBrands(region);
}

// ---- 品牌详情弹窗 ----
function openBrandModal(brandId) {
    const brand = BRANDS.find(b => b.id === brandId);
    if (!brand) return;
    currentBrandId = brandId;

    // document.getElementById('brandModalLogo').textContent    = brand.logo;
    document.getElementById('brandModalLogo').innerHTML =
        `<img src="${brand.logo}" alt="${brand.name}" onerror="this.textContent='🚗'">`;
    document.getElementById('brandModalOrigin').textContent  = brand.origin + ' · ' + brand.name;
    document.getElementById('brandModalName').textContent    = brand.nameZh;
    document.getElementById('brandModalDesc').textContent    = brand.desc;
    document.getElementById('brandStatFounded').textContent  = brand.founded;
    document.getElementById('brandStatModels').textContent   = brand.models + '款';
    document.getElementById('brandStatPrice').textContent    = brand.priceFrom + '+';

    const vehicleHtml = brand.vehicles.map(v => `
        <div class="brand-vehicle-item" onclick="filterVehiclesById('${v.category}'); closeBrandModal();">
            <span>${brand.nameZh} ${v.name}</span>
            <span class="price">¥ ${v.price} 万起</span>
        </div>
    `).join('');

    document.getElementById('brandModalVehicles').innerHTML = `
        <h5>代表车型</h5>
        <div class="brand-vehicle-list">${vehicleHtml}</div>
    `;

    document.getElementById('brandModal').style.display = 'flex';
}

function closeBrandModal() {
    document.getElementById('brandModal').style.display = 'none';
}

function viewBrandAllVehicles() {
    closeBrandModal();
    location.href = 'vehicles.html?brandId=' + currentBrandId;
}

// ---- 加载车型列表 ----
function loadVehicles(category) {
    const grid = document.getElementById('vehiclesGrid');
    grid.innerHTML = '<p class="loading-tip">加载中...</p>';

    let url = API_BASE + '/vehicles/featured';
    if (category) url = API_BASE + '/vehicles?category=' + category;

    fetch(url)
        .then(r => r.json())
        .then(result => {
            if (result.code === 200) {
                allVehicles = result.data;
                renderVehicles(result.data);
            } else {
                grid.innerHTML = '<p class="loading-tip">加载失败，请刷新重试</p>';
            }
        })
        .catch(() => {
            grid.innerHTML = '<p class="loading-tip">网络异常，请检查后端是否启动</p>';
        });
}

// ---- 渲染车型卡片 ----
function renderVehicles(vehicles) {
    const grid = document.getElementById('vehiclesGrid');
    if (!vehicles || vehicles.length === 0) {
        grid.innerHTML = '<p class="loading-tip">暂无该分类车型</p>';
        return;
    }
    grid.innerHTML = vehicles.map(v => `
        <div class="vehicle-card fade-up" onclick="goDetail(${v.id})">
            <div class="vehicle-card-img" style="background:${getCategoryColor(v.category)}">
                ${v.imageUrl ? `<img src="${v.imageUrl}" alt="${v.name}">` : '🚗'}
                ${v.badge && v.badge !== 'none'
                    ? `<span class="vehicle-badge badge-${v.badge}">${v.badgeText}</span>` : ''}
            </div>
            <div class="vehicle-info">
                <div class="vehicle-brand">${v.brandName || ''} · ${v.brandNameZh || ''}</div>
                <div class="vehicle-name">${v.name}</div>
                <div class="vehicle-specs">
                    <span>${v.power} HP</span>
                    <span>${v.acceleration}s 加速</span>
                    <span>${v.fuelType === 'electric' ? '纯电动' : v.fuelType === 'hybrid' ? '混动' : '燃油'}</span>
                </div>
                <div class="vehicle-footer">
                    <div class="vehicle-price">¥ <b>${v.priceFrom}</b> 万起</div>
                    <button class="vehicle-btn">查看详情 →</button>
                </div>
            </div>
        </div>
    `).join('');
    initScrollAnimation();
}

// ---- 分类筛选 ----
function filterVehicles(btn, category) {
    document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    loadVehicles(category);
}

// ---- 通过分类ID筛选（供其他地方调用）----
function filterVehiclesById(category) {
    document.getElementById('vehicles').scrollIntoView({ behavior: 'smooth' });
    const btn = Array.from(document.querySelectorAll('.filter-btn')).find(b => {
        const map = { sedan:'豪华轿车', suv:'豪华SUV', sports:'超级跑车', ev:'新能源汽车', '':'全部' };
        return b.textContent.trim() === (map[category] || '全部');
    });
    if (btn) filterVehicles(btn, category);
    else loadVehicles(category);
}

// ---- 跳转详情 ----
function goDetail(id) {
    window.location.href = 'detail.html?id=' + id;
}

// ---- 滚动定位 ----
function scrollToVehicles() {
    document.getElementById('vehicles').scrollIntoView({ behavior: 'smooth' });
}
function scrollToBrands() {
    document.getElementById('brands').scrollIntoView({ behavior: 'smooth' });
}

// ---- 预约弹窗 ----
function openBooking() {
    document.getElementById('bookingModal').style.display = 'flex';
}
function closeBooking() {
    document.getElementById('bookingModal').style.display = 'none';
}

function loadVehicleOptions() {
    fetch(API_BASE + '/vehicles/featured')
        .then(r => r.json())
        .then(result => {
            if (result.code !== 200) return;
            const sel = document.getElementById('bookVehicleId');
            result.data.forEach(v => {
                const opt = document.createElement('option');
                opt.value = v.id;
                opt.textContent = (v.brandNameZh || '') + ' ' + v.name;
                sel.appendChild(opt);
            });
        });
}

function submitBooking() {
    const data = {
        vehicleId:   parseInt(document.getElementById('bookVehicleId').value),
        name:        document.getElementById('bookName').value.trim(),
        phone:       document.getElementById('bookPhone').value.trim(),
        appointDate: document.getElementById('bookDate').value,
        appointTime: document.getElementById('bookTime').value
    };
    if (!data.name || !data.phone || !data.vehicleId || !data.appointDate) {
        alert('请填写完整预约信息'); return;
    }
    fetch(API_BASE + '/test-drive', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    })
    .then(r => r.json())
    .then(result => {
        if (result.code === 200) { alert('预约成功！我们将尽快与您联系'); closeBooking(); }
        else alert('预约失败：' + result.message);
    })
    .catch(() => alert('网络异常，请稍后重试'));
}

// ---- 点弹窗遮罩关闭 ----
document.addEventListener('click', function(e) {
    if (e.target.id === 'bookingModal') closeBooking();
    if (e.target.id === 'brandModal') closeBrandModal();
});

// ---- 滚动浮现动画 ----
function initScrollAnimation() {
    const observer = new IntersectionObserver(entries => {
        entries.forEach(entry => {
            if (entry.isIntersecting) entry.target.classList.add('visible');
        });
    }, { threshold: 0.1 });
    document.querySelectorAll('.fade-up').forEach(el => observer.observe(el));
}

// ---- 分类背景色 ----
function getCategoryColor(category) {
    return '#f4f6fa';
}
