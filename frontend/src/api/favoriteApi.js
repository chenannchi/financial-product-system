import axios from 'axios'
import { mockFavoriteApi } from './mockFavoriteApi'

const http = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || '' })
const forceMockApi = import.meta.env.VITE_USE_MOCK_API === 'true'
const useMockQuery =
  forceMockApi || import.meta.env.VITE_USE_MOCK_FAVORITE_QUERY === 'true'
const useMockAdd =
  forceMockApi || import.meta.env.VITE_USE_MOCK_FAVORITE_ADD === 'true'
const useMockOtherMutations =
  forceMockApi || import.meta.env.VITE_USE_MOCK_FAVORITE_MUTATIONS !== 'false'

export const favoriteApi = {
  getFavorites(userId) {
    if (useMockQuery) return mockFavoriteApi.getFavorites(userId)
    return http
      .get('/api/favorite-products', { params: { userId } })
      .then(({ data }) => data)
  },

  addFavorite(payload) {
    if (useMockAdd) return mockFavoriteApi.addFavorite(payload)
    const { plannedDebitAccount, ...fields } = payload
    return http
      .post('/api/favorite-products', { ...fields, account: plannedDebitAccount })
      .then(({ data }) => data)
  },

  updateFavorite(sn, payload) {
    if (useMockOtherMutations) return mockFavoriteApi.updateFavorite(sn, payload)
    const { plannedDebitAccount, ...fields } = payload
    return http
      .put(`/api/favorite-products/${sn}`, { ...fields, account: plannedDebitAccount })
      .then(({ data }) => data)
  },

  deleteFavorite(sn) {
    if (useMockOtherMutations) return mockFavoriteApi.deleteFavorite(sn)
    return http.delete(`/api/favorite-products/${sn}`).then(({ data }) => data)
  },
}
