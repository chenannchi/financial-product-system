import axios from 'axios'
import { mockFavoriteApi } from './mockFavoriteApi'

const http = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || '' })
const forceMockApi = import.meta.env.VITE_USE_MOCK_API === 'true'
const useMockQuery =
  forceMockApi || import.meta.env.VITE_USE_MOCK_FAVORITE_QUERY === 'true'
const useMockAdd =
  forceMockApi ||
  useMockQuery ||
  import.meta.env.VITE_USE_MOCK_FAVORITE_ADD === 'true'
const useMockUpdate =
  forceMockApi ||
  useMockQuery ||
  import.meta.env.VITE_USE_MOCK_FAVORITE_UPDATE === 'true' ||
  import.meta.env.VITE_USE_MOCK_FAVORITE_MUTATIONS === 'true'
const useMockDelete =
  forceMockApi ||
  useMockQuery ||
  import.meta.env.VITE_USE_MOCK_FAVORITE_DELETE === 'true' ||
  import.meta.env.VITE_USE_MOCK_FAVORITE_MUTATIONS === 'true'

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

  updateFavorite(sn, userId, payload) {
    if (useMockUpdate) return mockFavoriteApi.updateFavorite(sn, payload)
    const { plannedDebitAccount, ...fields } = payload
    return http
      .put(
        `/api/favorite-products/${sn}`,
        { ...fields, account: plannedDebitAccount },
        { params: { userId } },
      )
      .then(({ data }) => data)
  },

  deleteFavorite(sn, userId) {
    if (useMockDelete) return mockFavoriteApi.deleteFavorite(sn)
    return http.delete(`/api/favorite-products/${sn}`, { params: { userId } })
  },
}
