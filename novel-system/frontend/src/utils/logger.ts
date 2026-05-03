// 日志级别枚举
export enum LogLevel {
  DEBUG = 0,
  INFO = 1,
  WARN = 2,
  ERROR = 3,
  NONE = 4,
}

// 日志配置
interface LoggerConfig {
  level: LogLevel
  enableInProd: boolean
  prefix: string
}

// 默认配置：开发环境输出 INFO，生产环境仅 ERROR
const isDev = import.meta.env.DEV

const defaultConfig: LoggerConfig = {
  level: isDev ? LogLevel.INFO : LogLevel.ERROR,
  enableInProd: false,
  prefix: '[Novel]',
}

class Logger {
  private config: LoggerConfig

  constructor(config: Partial<LoggerConfig> = {}) {
    this.config = { ...defaultConfig, ...config }
  }

  // 调试日志（仅开发环境）
  debug(...args: unknown[]): void {
    if (this.shouldLog(LogLevel.DEBUG)) {
      console.debug(this.formatMessage('DEBUG'), ...args)
    }
  }

  // 信息日志
  info(...args: unknown[]): void {
    if (this.shouldLog(LogLevel.INFO)) {
      console.info(this.formatMessage('INFO'), ...args)
    }
  }

  // 警告日志
  warn(...args: unknown[]): void {
    if (this.shouldLog(LogLevel.WARN)) {
      console.warn(this.formatMessage('WARN'), ...args)
    }
  }

  // 错误日志
  error(...args: unknown[]): void {
    if (this.shouldLog(LogLevel.ERROR)) {
      console.error(this.formatMessage('ERROR'), ...args)
    }
  }

  // 判断是否应该输出日志
  private shouldLog(level: LogLevel): boolean {
    if (!isDev && !this.config.enableInProd && level < LogLevel.ERROR) {
      return false
    }
    return level >= this.config.level
  }

  // 格式化日志前缀
  private formatMessage(level: string): string {
    return `${this.config.prefix}[${level}]`
  }

  // 动态设置日志级别
  setLevel(level: LogLevel): void {
    this.config.level = level
  }
}

// 导出单例实例
export const logger = new Logger()

// 导出创建自定义 Logger 的方法
export function createLogger(config: Partial<LoggerConfig> = {}): Logger {
  return new Logger(config)
}

export default logger
