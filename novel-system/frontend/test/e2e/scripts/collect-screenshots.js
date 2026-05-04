import fs from 'fs'
import path from 'path'
import { fileURLToPath } from 'url'

const __filename = fileURLToPath(import.meta.url)
const __dirname = path.dirname(__filename)

const testResultsDir = path.join(__dirname, '..', '..', '..', 'test-results')
const screenshotsDir = path.join(testResultsDir, 'all-screenshots')

// 创建统一截图文件夹
if (!fs.existsSync(screenshotsDir)) {
  fs.mkdirSync(screenshotsDir, { recursive: true })
  console.log('✅ 创建截图文件夹: all-screenshots')
} else {
  // 清空旧截图
  fs.readdirSync(screenshotsDir).forEach(file => {
    fs.rmSync(path.join(screenshotsDir, file))
  })
  console.log('🗑️  清空旧截图')
}

// 递归查找所有截图
function collectScreenshots(dir, testFile = '') {
  const items = fs.readdirSync(dir)
  
  items.forEach(item => {
    const fullPath = path.join(dir, item)
    const stat = fs.statSync(fullPath)
    
    if (stat.isDirectory()) {
      // 如果是测试文件夹，继续递归
      collectScreenshots(fullPath, item)
    } else if (item.endsWith('.png')) {
      // 复制截图到统一文件夹
      const destName = `${testFile}-${item}`
      fs.copyFileSync(fullPath, path.join(screenshotsDir, destName))
      console.log(`📸 收集: ${destName}`)
    }
  })
}

// 开始收集
collectScreenshots(testResultsDir)

// 统计结果
const screenshotCount = fs.readdirSync(screenshotsDir).filter(f => f.endsWith('.png')).length
console.log(`\n✅ 完成！共收集 ${screenshotCount} 张截图`)
console.log(`📁 截图位置: ${screenshotsDir}`)
