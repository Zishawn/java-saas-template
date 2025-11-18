/**
 * 导航栏功能
 * 处理导航栏的滚动效果
 */

// 等待 DOM 加载完成后再执行
document.addEventListener('DOMContentLoaded', function() {
    initNavbarScroll();
});

/**
 * 初始化导航栏滚动效果
 */
function initNavbarScroll() {
    const navbar = document.querySelector('nav');
    if (navbar) {
        window.addEventListener('scroll', () => {
            const currentScroll = window.pageYOffset;
            if (currentScroll > 100) {
                navbar.classList.add('shadow-md');
            } else {
                navbar.classList.remove('shadow-md');
            }
        });
    }
}

