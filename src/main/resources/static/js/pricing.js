/**
 * 价格方案功能
 * 处理月付/年付切换功能
 */

// 等待 DOM 加载完成后再执行
document.addEventListener('DOMContentLoaded', function() {
    initPricingToggle();
});

/**
 * 初始化价格方案切换功能（月付/年付）
 */
function initPricingToggle() {
    const monthlyBtn = document.getElementById('monthly-btn');
    const yearlyBtn = document.getElementById('yearly-btn');
    
    if (!monthlyBtn || !yearlyBtn) {
        // 如果没有价格切换按钮，说明不在价格页面，直接返回
        return;
    }
    
    // 默认显示月付
    let isMonthly = true;
    
    // 月付按钮点击事件
    monthlyBtn.addEventListener('click', function() {
        if (!isMonthly) {
            isMonthly = true;
            updatePricingDisplay(true);
        }
    });
    
    // 年付按钮点击事件
    yearlyBtn.addEventListener('click', function() {
        if (isMonthly) {
            isMonthly = false;
            updatePricingDisplay(false);
        }
    });
    
    /**
     * 更新价格显示
     * @param {boolean} monthly - 是否为月付模式
     */
    function updatePricingDisplay(monthly) {
        const monthlyPrices = document.querySelectorAll('.pricing-price-monthly');
        const yearlyPrices = document.querySelectorAll('.pricing-price-yearly');
        
        if (monthly) {
            // 切换到月付
            monthlyBtn.classList.add('bg-green-500', 'text-white');
            monthlyBtn.classList.remove('text-gray-600', 'hover:text-gray-900');
            yearlyBtn.classList.remove('bg-green-500', 'text-white');
            yearlyBtn.classList.add('text-gray-600', 'hover:text-gray-900');
            
            monthlyPrices.forEach(el => el.classList.remove('hidden'));
            yearlyPrices.forEach(el => el.classList.add('hidden'));
        } else {
            // 切换到年付
            yearlyBtn.classList.add('bg-green-500', 'text-white');
            yearlyBtn.classList.remove('text-gray-600', 'hover:text-gray-900');
            monthlyBtn.classList.remove('bg-green-500', 'text-white');
            monthlyBtn.classList.add('text-gray-600', 'hover:text-gray-900');
            
            monthlyPrices.forEach(el => el.classList.add('hidden'));
            yearlyPrices.forEach(el => el.classList.remove('hidden'));
        }
    }
}

