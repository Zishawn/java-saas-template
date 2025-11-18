/**
 * FAQ 功能
 * 处理常见问题的展开/折叠功能
 */

let faqInitialized = false; // 防止重复初始化

// 等待 DOM 加载完成后再执行
document.addEventListener('DOMContentLoaded', function() {
    if (!initFaqToggle()) {
        // 如果初始化失败（元素可能还未加载），延迟重试
        console.log('FAQ 初始化失败，将在 500ms 后重试');
        setTimeout(function() {
            initFaqToggle();
        }, 500);
    }
});

/**
 * 初始化 FAQ 展开/折叠功能
 */
function initFaqToggle() {
    const faqList = document.getElementById('faq-list');
    if (!faqList) {
        console.warn('找不到 #faq-list 元素');
        return false;
    }
    
    if (faqInitialized) {
        console.log('FAQ 功能已经初始化，跳过');
        return true;
    }
    
    console.log('找到 #faq-list 元素，初始化 FAQ 功能');
    
    // 使用事件委托，在父容器上监听点击事件
    faqList.addEventListener('click', function(e) {
        // 找到被点击的按钮（可能是按钮本身或其子元素）
        const questionButton = e.target.closest('.faq-question');
        
        if (!questionButton) {
            // 点击的不是 FAQ 按钮，忽略
            return;
        }
        
        e.preventDefault();
        e.stopPropagation();
        
        console.log('FAQ 按钮被点击');
        
        // 从按钮向上查找 faq-item
        let faqItem = questionButton.closest('.faq-item');
        
        // 如果找不到，尝试直接使用父元素（可能是 Thymeleaf 渲染问题）
        if (!faqItem) {
            faqItem = questionButton.parentElement;
            console.warn('使用父元素作为 faq-item:', faqItem);
        }
        
        if (!faqItem) {
            console.error('找不到 faq-item');
            return;
        }
        
        console.log('找到 faq-item');
        
        // 查找答案和图标
        const answer = faqItem.querySelector('.faq-answer');
        const icon = questionButton.querySelector('.faq-icon');
        
        if (!answer) {
            console.error('找不到 faq-answer');
            return;
        }
        
        if (!icon) {
            console.error('找不到 faq-icon');
            return;
        }
        
        // 切换显示状态 - 使用 CSS 类切换
        const isHidden = answer.classList.contains('faq-answer-hidden');
        
        if (isHidden) {
            // 展开：移除隐藏类，添加显示类
            console.log('执行展开操作');
            answer.classList.remove('faq-answer-hidden');
            answer.classList.add('faq-answer-visible');
            icon.classList.remove('fa-chevron-down');
            icon.classList.add('fa-chevron-up');
        } else {
            // 折叠：移除显示类，添加隐藏类
            console.log('执行折叠操作');
            answer.classList.remove('faq-answer-visible');
            answer.classList.add('faq-answer-hidden');
            icon.classList.remove('fa-chevron-up');
            icon.classList.add('fa-chevron-down');
        }
    });
    
    faqInitialized = true; // 标记已初始化
    return true;
}

