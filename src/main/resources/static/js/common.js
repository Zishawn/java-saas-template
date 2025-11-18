/**
 * 公共 JavaScript 功能
 * 包含所有页面共用的功能
 */

// 等待 DOM 加载完成后再执行
document.addEventListener('DOMContentLoaded', function() {
    // 平滑滚动
    initSmoothScroll();
});

/**
 * 初始化平滑滚动功能
 */
function initSmoothScroll() {
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({ behavior: 'smooth', block: 'start' });
            }
        });
    });
}

