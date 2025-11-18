/**
 * 主题切换功能
 * 支持：白天模式、夜间模式、自动模式（跟随系统）
 */

// 主题模式枚举
const ThemeMode = {
    LIGHT: 'light',
    DARK: 'dark',
    AUTO: 'auto'
};

// 存储键名
const THEME_STORAGE_KEY = 'theme-mode';

// 等待 DOM 加载完成后再执行
document.addEventListener('DOMContentLoaded', function() {
    initTheme();
});

/**
 * 初始化主题
 */
function initTheme() {
    // 获取保存的主题模式，默认为自动
    const savedTheme = localStorage.getItem(THEME_STORAGE_KEY) || ThemeMode.AUTO;
    
    // 应用主题
    applyTheme(savedTheme);
    
    // 初始化主题切换按钮
    initThemeToggle();
    
    // 更新激活的选项（延迟执行，确保 DOM 已加载）
    setTimeout(() => {
        updateActiveOption();
    }, 100);
}

/**
 * 应用主题
 * @param {string} mode - 主题模式：'light', 'dark', 'auto'
 */
function applyTheme(mode) {
    const html = document.documentElement;
    const themeButton = document.getElementById('theme-toggle-btn');
    const themeIcon = document.getElementById('theme-icon');
    
    // 移除所有主题类
    html.classList.remove('light', 'dark');
    
    let actualTheme = mode;
    
    // 如果是自动模式，检测系统主题
    if (mode === ThemeMode.AUTO) {
        const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
        actualTheme = prefersDark ? ThemeMode.DARK : ThemeMode.LIGHT;
    }
    
    // 应用主题类
    html.classList.add(actualTheme);
    
    // 更新按钮图标
    if (themeIcon) {
        if (mode === ThemeMode.AUTO) {
            themeIcon.className = 'fas fa-adjust';
            themeIcon.title = '自动模式（跟随系统）';
        } else if (mode === ThemeMode.DARK) {
            themeIcon.className = 'fas fa-moon';
            themeIcon.title = '深色模式';
        } else {
            themeIcon.className = 'fas fa-sun';
            themeIcon.title = '浅色模式';
        }
    }
    
    // 更新激活的选项
    updateActiveOption();
    
    // 保存到 localStorage
    localStorage.setItem(THEME_STORAGE_KEY, mode);
}

/**
 * 初始化主题切换按钮和下拉菜单
 */
function initThemeToggle() {
    const themeButton = document.getElementById('theme-toggle-btn');
    const themeDropdown = document.getElementById('theme-dropdown');
    const themeOptions = document.querySelectorAll('.theme-option');
    
    if (!themeButton || !themeDropdown) {
        return;
    }
    
    // 点击按钮显示/隐藏下拉菜单
    themeButton.addEventListener('click', function(e) {
        e.stopPropagation();
        themeDropdown.classList.toggle('hidden');
        updateActiveOption();
    });
    
    // 点击选项切换主题
    themeOptions.forEach(option => {
        option.addEventListener('click', function() {
            const theme = this.getAttribute('data-theme');
            applyTheme(theme);
            themeDropdown.classList.add('hidden');
        });
    });
    
    // 点击页面其他地方关闭下拉菜单
    document.addEventListener('click', function(e) {
        if (!themeButton.contains(e.target) && !themeDropdown.contains(e.target)) {
            themeDropdown.classList.add('hidden');
        }
    });
    
    // 监听系统主题变化（仅在自动模式下生效）
    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', function(e) {
        const currentMode = localStorage.getItem(THEME_STORAGE_KEY) || ThemeMode.AUTO;
        if (currentMode === ThemeMode.AUTO) {
            applyTheme(ThemeMode.AUTO);
        }
    });
}

/**
 * 更新当前激活的选项样式
 */
function updateActiveOption() {
    const currentTheme = localStorage.getItem(THEME_STORAGE_KEY) || ThemeMode.AUTO;
    const themeOptions = document.querySelectorAll('.theme-option');
    
    if (themeOptions.length === 0) {
        return; // DOM 未加载完成，直接返回
    }
    
    themeOptions.forEach(option => {
        const theme = option.getAttribute('data-theme');
        if (theme === currentTheme) {
            option.classList.add('bg-gray-100', 'dark:bg-gray-700');
        } else {
            option.classList.remove('bg-gray-100', 'dark:bg-gray-700');
        }
    });
}

/**
 * 获取当前主题模式
 * @returns {string} 当前主题模式
 */
function getCurrentTheme() {
    return localStorage.getItem(THEME_STORAGE_KEY) || ThemeMode.AUTO;
}

