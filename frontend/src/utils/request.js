import axios from 'axios';
import { Message, MessageBox } from 'element-ui';

const service = axios.create({
    baseURL: import.meta.env.VITE_APP_BASE_API || '/api',
    timeout: 5000
});

service.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers['Authorization'] = 'Bearer ' + token;
        }
        return config;
    },
    error => {
        console.log(error);
        return Promise.reject(error);
    }
);

service.interceptors.response.use(
    response => {
        // 处理文件下载
        if (response.config.responseType === 'blob') {
            return response.data;
        }
        const res = response.data;
        if (res.code !== 200) {
            Message({
                message: res.msg || 'Error',
                type: 'error',
                duration: 5000
            });
            // Token过期或无效
            if (res.code === 401 || res.code === 403) {
                MessageBox.confirm('登录状态已过期，您可以继续留在该页面，或者重新登录', '系统提示', {
                    confirmButtonText: '重新登录',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(() => {
                    localStorage.removeItem('token');
                    location.reload();
                });
            }
            return Promise.reject(new Error(res.msg || 'Error'));
        } else {
            return res;
        }
    },
    error => {
        console.log('err' + error);
        Message({
            message: error.message,
            type: 'error',
            duration: 5000
        });
        return Promise.reject(error);
    }
);

export default service;
