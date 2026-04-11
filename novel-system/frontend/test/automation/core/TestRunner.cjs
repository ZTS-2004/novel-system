const path = require('path');
const fs = require('fs');

class TestRunner {
    constructor() {
        this.tests = [];
        this.beforeEachHooks = [];
        this.afterEachHooks = [];
        this.beforeAllHooks = [];
        this.afterAllHooks = [];
        this.currentTestName = '';
        this.testResults = [];
        this.startTime = null;
    }

    static get Instance() {
        if (!TestRunner.instance) {
            TestRunner.instance = new TestRunner();
        }
        return TestRunner.instance;
    }

    test(name, fn) {
        this.tests.push({ name, fn, type: 'sync' });
        return this;
    }

    asyncTest(name, fn) {
        this.tests.push({ name, fn, type: 'async' });
        return this;
    }

    skip(name, fn) {
        console.log(`⏭ 跳过测试: ${name}`);
        return this;
    }

    only(name, fn) {
        this.tests = this.tests.filter(t => t.name === name);
        this.tests.push({ name, fn, type: 'sync' });
        return this;
    }

    beforeAll(fn) {
        this.beforeAllHooks.push(fn);
        return this;
    }

    afterAll(fn) {
        this.afterAllHooks.push(fn);
        return this;
    }

    beforeEach(fn) {
        this.beforeEachHooks.push(fn);
        return this;
    }

    afterEach(fn) {
        this.afterEachHooks.push(fn);
        return this;
    }

    async run(context = {}) {
        this.testResults = [];
        this.startTime = Date.now();

        console.log('\n' + '='.repeat(70));
        console.log('🚀 开始执行自动化测试');
        console.log('='.repeat(70));
        console.log(`📅 测试时间: ${new Date().toLocaleString('zh-CN')}`);
        console.log(`📋 测试用例数: ${this.tests.length}`);
        console.log('='.repeat(70) + '\n');

        for (const hook of this.beforeAllHooks) {
            await hook(context);
        }

        for (const test of this.tests) {
            await this.runTest(test, context);
        }

        for (const hook of this.afterAllHooks) {
            await hook(context);
        }

        return this.getSummary();
    }

    async runTest(test, context) {
        this.currentTestName = test.name;
        const testContext = { ...context, currentTest: test.name };

        for (const hook of this.beforeEachHooks) {
            await hook(testContext);
        }

        const startTime = Date.now();
        let result = {
            name: test.name,
            status: 'SKIP',
            duration: 0,
            error: null,
            screenshot: null,
            timestamp: new Date().toISOString()
        };

        try {
            if (test.type === 'async') {
                await test.fn(testContext);
            } else {
                await Promise.resolve(test.fn(testContext));
            }
            result.status = 'PASS';
            console.log(`   ✓ ${test.name} - 通过 (${Date.now() - startTime}ms)`);
        } catch (error) {
            result.status = 'FAIL';
            result.error = {
                message: error.message,
                stack: error.stack
            };
            console.log(`   ✗ ${test.name} - 失败: ${error.message}`);
        }

        result.duration = Date.now() - startTime;

        for (const hook of this.afterEachHooks) {
            try {
                await hook(testContext, result);
            } catch (e) {
                console.error(`   ⚠ afterEach hook error: ${e.message}`);
            }
        }

        this.testResults.push(result);
        this.currentTestName = '';
        return result;
    }

    getSummary() {
        const total = this.testResults.length;
        const passed = this.testResults.filter(r => r.status === 'PASS').length;
        const failed = this.testResults.filter(r => r.status === 'FAIL').length;
        const skipped = this.testResults.filter(r => r.status === 'SKIP').length;
        const totalDuration = this.testResults.reduce((sum, r) => sum + r.duration, 0);
        const passRate = total > 0 ? ((passed / total) * 100).toFixed(2) : 0;

        return {
            total,
            passed,
            failed,
            skipped,
            passRate,
            totalDuration,
            results: this.testResults,
            startTime: this.startTime,
            endTime: Date.now()
        };
    }

    getResults() {
        return this.testResults;
    }

    static reset() {
        TestRunner.instance = new TestRunner();
    }
}

class Assert {
    static isTrue(condition, message = 'Expected true but got false') {
        if (!condition) throw new Error(message);
    }

    static isFalse(condition, message = 'Expected false but got true') {
        if (condition) throw new Error(message);
    }

    static equals(actual, expected, message = '') {
        const msg = message || `Expected ${expected} but got ${actual}`;
        if (actual !== expected) throw new Error(msg);
    }

    static notEquals(actual, expected, message = '') {
        const msg = message || `Expected not ${expected} but got ${actual}`;
        if (actual === expected) throw new Error(msg);
    }

    static isNull(value, message = 'Expected null but got something else') {
        if (value !== null) throw new Error(message);
    }

    static isNotNull(value, message = 'Expected something but got null') {
        if (value === null || value === undefined) throw new Error(message);
    }

    static contains(haystack, needle, message = '') {
        const msg = message || `Expected "${haystack}" to contain "${needle}"`;
        if (!haystack.includes(needle)) throw new Error(msg);
    }

    static matches(regex, value, message = '') {
        const msg = message || `Expected "${value}" to match ${regex}`;
        if (!regex.test(value)) throw new Error(msg);
    }

    static throws(fn, message = 'Expected function to throw') {
        try {
            fn();
            throw new Error(message);
        } catch (e) {
            if (e.message === message) throw e;
        }
    }

    static async throwsAsync(asyncFn, message = 'Expected async function to throw') {
        try {
            await asyncFn();
            throw new Error(message);
        } catch (e) {
            if (e.message === message) throw e;
        }
    }

    static isEmpty(value, message = 'Expected empty but got something') {
        if (value && value.length !== 0) throw new Error(message);
    }

    static isNotEmpty(value, message = 'Expected something but got empty') {
        if (!value || value.length === 0) throw new Error(message);
    }
}

module.exports = { TestRunner, Assert };