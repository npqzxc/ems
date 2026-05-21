import Vue from 'vue';
import Vuex from 'vuex';

Vue.use(Vuex);

export default new Vuex.Store({
    state: {
        token: localStorage.getItem('token') || '',
        roleName: localStorage.getItem('roleName') || '普通员工',
        user: null
    },
    mutations: {
        SET_TOKEN: (state, token) => {
            state.token = token;
            localStorage.setItem('token', token);
        },
        SET_ROLENAME: (state, roleName) => {
            state.roleName = roleName;
            localStorage.setItem('roleName', roleName);
        },
        REMOVE_TOKEN: (state) => {
            state.token = '';
            state.roleName = '';
            localStorage.removeItem('token');
            localStorage.removeItem('roleName');
        }
    },
    actions: {
        login({ commit }, payload) {
            commit('SET_TOKEN', payload.token);
            commit('SET_ROLENAME', payload.roleName);
        },
        logout({ commit }) {
            commit('REMOVE_TOKEN');
        }
    }
});
