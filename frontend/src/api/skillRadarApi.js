import axios from 'axios'

const api = axios.create({ baseURL: '/api' })

export const analyzeUser = (username) => api.post(`/analyze/${username}`)
export const getDashboard = (username) => api.get(`/dashboard/${username}`)
export const getSkills = (username) => api.get(`/skills/${username}`)
export const getRecommendations = (username) => api.get(`/recommendations/${username}`)
export const getJobRoles = (username) => api.get(`/jobroles/${username}`)
export const getRepos = (username) => api.get(`/repos/${username}`)
