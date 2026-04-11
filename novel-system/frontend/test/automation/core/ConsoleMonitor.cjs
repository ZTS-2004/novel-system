class ConsoleMonitor {
    constructor() {
        this.consoleErrors = [];
        this.networkErrors = [];
        this.resourceErrors = [];
        this.listeners = [];
    }

    start(page) {
        this.page = page;
        this.consoleErrors = [];
        this.networkErrors = [];
        this.resourceErrors = [];

        this.page.on('console', msg => {
            if (msg.type() === 'error') {
                const error = {
                    type: 'console_error',
                    message: msg.text(),
                    location: msg.location(),
                    timestamp: new Date().toISOString()
                };
                this.consoleErrors.push(error);
                this.notifyListeners(error);
            }
        });

        this.page.on('pageerror', error => {
            const err = {
                type: 'page_error',
                message: error.message,
                stack: error.stack,
                timestamp: new Date().toISOString()
            };
            this.consoleErrors.push(err);
            this.notifyListeners(err);
        });

        this.page.on('requestfailed', request => {
            const failure = request.failure();
            const error = {
                type: 'network_error',
                url: request.url(),
                method: request.method(),
                resourceType: request.resourceType(),
                errorText: failure ? failure.errorText : 'Unknown error',
                timestamp: new Date().toISOString()
            };
            this.networkErrors.push(error);
            this.notifyListeners(error);
        });

        this.page.on('response', response => {
            if (!response.ok() && response.status() >= 400) {
                const error = {
                    type: 'http_error',
                    url: response.url(),
                    status: response.status(),
                    statusText: response.statusText(),
                    timestamp: new Date().toISOString()
                };
                this.networkErrors.push(error);
                this.notifyListeners(error);
            }
        });

        this.page.on('crash', () => {
            const error = {
                type: 'page_crash',
                message: 'Page crashed',
                timestamp: new Date().toISOString()
            };
            this.consoleErrors.push(error);
            this.notifyListeners(error);
        });
    }

    addListener(callback) {
        this.listeners.push(callback);
    }

    removeListener(callback) {
        this.listeners = this.listeners.filter(l => l !== callback);
    }

    notifyListeners(error) {
        this.listeners.forEach(listener => {
            try {
                listener(error);
            } catch (e) {
                console.error('Error in console monitor listener:', e);
            }
        });
    }

    getErrors() {
        return {
            consoleErrors: this.consoleErrors,
            networkErrors: this.networkErrors,
            resourceErrors: this.resourceErrors,
            total: this.consoleErrors.length + this.networkErrors.length + this.resourceErrors.length
        };
    }

    getConsoleErrors() {
        return this.consoleErrors;
    }

    getNetworkErrors() {
        return this.networkErrors;
    }

    clear() {
        this.consoleErrors = [];
        this.networkErrors = [];
        this.resourceErrors = [];
    }

    async captureNetworkLogs() {
        const logs = [];
        this.page.on('request', request => {
            logs.push({
                type: 'request',
                url: request.url(),
                method: request.method(),
                headers: request.headers(),
                timestamp: new Date().toISOString()
            });
        });
        this.page.on('response', response => {
            logs.push({
                type: 'response',
                url: response.url(),
                status: response.status(),
                timestamp: new Date().toISOString()
            });
        });
        return logs;
    }

    stop() {
        this.listeners = [];
    }
}

module.exports = ConsoleMonitor;