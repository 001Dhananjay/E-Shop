/**
 * DrinkMart — Frontend Application Logic
 * Handles product rendering, search, timer, header scroll, and API integration.
 */

const API_BASE = 'http://localhost:8080';

// ============ Sample Product Data (for demo when API is unavailable) ============
const sampleProducts = [
    { id: 1, productName: 'Coca-Cola Classic', brand: 'Coca-Cola', price: 40, discountPercentage: 10, discountedPrice: 36, rating: 4.5, stock: 150, inStock: true, categoryName: 'Cold Drinks', flavor: 'Original', volume: '500ml', imageUrl: 'https://images.unsplash.com/photo-1629203851122-3726ecdf080e?w=400&h=400&fit=crop', description: 'The classic taste of Coca-Cola in a 500ml bottle.' },
    { id: 2, productName: 'Pepsi Blue', brand: 'Pepsi', price: 38, discountPercentage: 15, discountedPrice: 32.30, rating: 4.3, stock: 200, inStock: true, categoryName: 'Cold Drinks', flavor: 'Berry', volume: '500ml', imageUrl: 'https://images.unsplash.com/photo-1553456558-aff63285bdd1?w=400&h=400&fit=crop', description: 'Refreshing Pepsi with a burst of berry flavor.' },
    { id: 3, productName: 'Dairy Milk Silk', brand: 'Cadbury', price: 150, discountPercentage: 20, discountedPrice: 120, rating: 4.8, stock: 80, inStock: true, categoryName: 'Chocolate', flavor: 'Silk', volume: '150g', imageUrl: 'https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400&h=400&fit=crop', description: 'Smooth and silky Cadbury Dairy Milk chocolate.' },
    { id: 4, productName: 'Sprite Lemon', brand: 'Sprite', price: 35, discountPercentage: 0, discountedPrice: 35, rating: 4.2, stock: 300, inStock: true, categoryName: 'Cold Drinks', flavor: 'Lemon', volume: '600ml', imageUrl: 'https://images.unsplash.com/photo-1625772299848-391b6a87d7b3?w=400&h=400&fit=crop', description: 'Clear, crisp, refreshing lemon-lime drink.' },
    { id: 5, productName: "Lay's Classic Salted", brand: "Lay's", price: 20, discountPercentage: 0, discountedPrice: 20, rating: 4.1, stock: 500, inStock: true, categoryName: 'Snacks', flavor: 'Salted', volume: '52g', imageUrl: 'https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=400&h=400&fit=crop', description: 'Crispy, crunchy, classic salted potato chips.' },
    { id: 6, productName: 'Red Bull Energy', brand: 'Red Bull', price: 125, discountPercentage: 5, discountedPrice: 118.75, rating: 4.6, stock: 0, inStock: false, categoryName: 'Cold Drinks', flavor: 'Original', volume: '250ml', imageUrl: 'https://images.unsplash.com/photo-1613478881427-1c3607ee7a59?w=400&h=400&fit=crop', description: 'Gives you wings! Premium energy drink.' },
    { id: 7, productName: 'Amul Butter Milk', brand: 'Amul', price: 25, discountPercentage: 0, discountedPrice: 25, rating: 4.4, stock: 100, inStock: true, categoryName: 'Dairy Products', flavor: 'Spicy', volume: '200ml', imageUrl: 'https://images.unsplash.com/photo-1628088062854-d1870b4553da?w=400&h=400&fit=crop', description: 'Refreshing spiced buttermilk by Amul.' },
    { id: 8, productName: 'Parle-G Biscuits', brand: 'Parle', price: 10, discountPercentage: 0, discountedPrice: 10, rating: 4.7, stock: 1000, inStock: true, categoryName: 'Biscuits', flavor: 'Glucose', volume: '80g', imageUrl: 'https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=400&h=400&fit=crop', description: "India's favorite glucose biscuit since 1939." },
];

// ============ DOM Ready ============
document.addEventListener('DOMContentLoaded', () => {
    initHeader();
    initMobileMenu();
    initCountdownTimer();
    renderProducts('trendingProducts', sampleProducts.slice(0, 4));
    renderProducts('bestsellerProducts', sampleProducts.slice(2, 6));
    initSearch();
    initNewsletter();
    initScrollAnimations();
});

// ============ Header Scroll Effect ============
function initHeader() {
    const header = document.getElementById('header');
    if (!header) return;
    window.addEventListener('scroll', () => {
        header.classList.toggle('scrolled', window.scrollY > 50);
    });
}

// ============ Mobile Menu ============
function initMobileMenu() {
    const toggle = document.getElementById('menuToggle');
    const menu = document.getElementById('navMenu');
    if (!toggle || !menu) return;
    toggle.addEventListener('click', () => menu.classList.toggle('open'));
    document.addEventListener('click', (e) => {
        if (!toggle.contains(e.target) && !menu.contains(e.target)) {
            menu.classList.remove('open');
        }
    });
}

// ============ Product Card Renderer ============
function renderProducts(containerId, products) {
    const container = document.getElementById(containerId);
    if (!container) return;

    container.innerHTML = products.map(p => `
        <a href="product-detail.html?id=${p.id}" class="glass-card product-card">
            <div class="product-card-image">
                <img src="${p.imageUrl}" alt="${p.productName}" loading="lazy">
                ${p.discountPercentage > 0 ? `<div class="product-card-badge"><span class="badge badge-discount">${p.discountPercentage}% OFF</span></div>` : ''}
                <div class="product-card-stock">
                    <span class="badge ${p.inStock ? 'badge-success' : 'badge-danger'}">${p.inStock ? 'In Stock' : 'Out of Stock'}</span>
                </div>
            </div>
            <div class="product-card-body">
                <div class="product-card-brand">${p.brand}</div>
                <div class="product-card-title">${p.productName}</div>
                <div class="product-card-meta">${p.flavor || ''} ${p.volume ? '· ' + p.volume : ''}</div>
                <div class="stars">${renderStars(p.rating)}</div>
                <div class="product-card-footer">
                    <div class="product-price">
                        <span class="current">₹${p.discountedPrice}</span>
                        ${p.discountPercentage > 0 ? `<span class="original">₹${p.price}</span>` : ''}
                    </div>
                </div>
            </div>
        </a>
    `).join('');
}

function renderStars(rating) {
    const full = Math.floor(rating);
    const half = rating % 1 >= 0.5 ? 1 : 0;
    const empty = 5 - full - half;
    return '★'.repeat(full) + (half ? '★' : '') + '<span class="star-empty">' + '★'.repeat(empty) + '</span>';
}

// ============ Countdown Timer ============
function initCountdownTimer() {
    const endDate = new Date();
    endDate.setDate(endDate.getDate() + 2);
    endDate.setHours(endDate.getHours() + 18);

    function update() {
        const now = new Date();
        const diff = endDate - now;
        if (diff <= 0) return;

        const days = Math.floor(diff / (1000 * 60 * 60 * 24));
        const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
        const mins = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
        const secs = Math.floor((diff % (1000 * 60)) / 1000);

        const daysEl = document.getElementById('timerDays');
        const hoursEl = document.getElementById('timerHours');
        const minsEl = document.getElementById('timerMins');
        const secsEl = document.getElementById('timerSecs');

        if (daysEl) daysEl.textContent = String(days).padStart(2, '0');
        if (hoursEl) hoursEl.textContent = String(hours).padStart(2, '0');
        if (minsEl) minsEl.textContent = String(mins).padStart(2, '0');
        if (secsEl) secsEl.textContent = String(secs).padStart(2, '0');
    }

    update();
    setInterval(update, 1000);
}

// ============ Search ============
function initSearch() {
    const input = document.getElementById('searchInput');
    if (!input) return;
    input.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            const keyword = input.value.trim();
            if (keyword) window.location.href = `products.html?search=${encodeURIComponent(keyword)}`;
        }
    });
}

// ============ Newsletter ============
function initNewsletter() {
    const form = document.getElementById('newsletterForm');
    if (!form) return;
    form.addEventListener('submit', (e) => {
        e.preventDefault();
        const btn = form.querySelector('button');
        btn.textContent = '✓ Subscribed!';
        btn.style.background = 'var(--success)';
        setTimeout(() => {
            btn.textContent = 'Subscribe';
            btn.style.background = '';
            form.reset();
        }, 3000);
    });
}

// ============ Scroll Animations ============
function initScrollAnimations() {
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('animate-fadeInUp');
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.1 });

    document.querySelectorAll('.section-header, .glass-card, .offers-banner, .newsletter').forEach(el => {
        el.style.opacity = '0';
        observer.observe(el);
    });
}

// ============ API Helper ============
async function fetchAPI(endpoint, options = {}) {
    try {
        const token = localStorage.getItem('drinkmart_token');
        const headers = { 'Content-Type': 'application/json', ...options.headers };
        if (token) headers['Authorization'] = `Bearer ${token}`;

        const response = await fetch(`${API_BASE}${endpoint}`, { ...options, headers });
        const data = await response.json();

        if (!response.ok) throw new Error(data.message || 'API request failed');
        return data;
    } catch (error) {
        console.error('API Error:', error);
        if (error.message === 'Failed to fetch') {
            throw new Error('Cannot connect to server. Make sure the Spring Boot backend is running on port 8080.');
        }
        throw error;
    }
}
