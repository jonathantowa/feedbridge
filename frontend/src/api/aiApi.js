import {api} from './commonApi.js';

export const askAiChatbot = (question, intentCode = null) => api('/ai/chat', {question, intentCode});
