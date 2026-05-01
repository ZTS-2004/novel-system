const fs = require('fs')
const path = require('path')

async function globalTeardown(config) {
  console.log('🧹 开始清理测试环境...')
  
  const resultsDir = path.resolve(__dirname, '../../../test-results')
  const screenshotsDir = path.resolve(resultsDir, 'screenshots')
  const videosDir = path.resolve(resultsDir, 'videos')
  const tracesDir = path.resolve(resultsDir, 'traces')
  
  const dirsToClean = [screenshotsDir, videosDir, tracesDir]
  
  for (const dir of dirsToClean) {
    if (fs.existsSync(dir)) {
      const files = fs.readdirSync(dir)
      if (files.length > 100) {
        console.log(`🗑️  清理 ${dir} 目录 (${files.length} 个文件)`)
        fs.rmSync(dir, { recursive: true, force: true })
        fs.mkdirSync(dir, { recursive: true })
      }
    }
  }
  
  console.log('✅ 测试环境清理完成')
}

module.exports = globalTeardown