const STORAGE_KEY = 'financial-favorites-records'

const initialFavorites = [
  {
    sn: 1,
    userId: 'demo',
    productName: '穩健收益債券基金',
    price: 10000,
    feeRate: 0.01,
    purchaseQuantity: 2,
    plannedDebitAccount: '012-345-678901',
  },
  {
    sn: 2,
    userId: 'demo',
    productName: '台灣優質 ETF',
    price: 18500,
    feeRate: 0.005,
    purchaseQuantity: 1,
    plannedDebitAccount: '012-345-678901',
  },
]

function readFavorites() {
  const stored = localStorage.getItem(STORAGE_KEY)
  return stored ? JSON.parse(stored) : initialFavorites
}

function saveFavorites(favorites) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(favorites))
}

export const mockFavoriteApi = {
  async getFavorites(userId) {
    return readFavorites().filter((favorite) => favorite.userId === userId)
  },

  async addFavorite(payload) {
    const favorites = readFavorites()
    const favorite = { ...payload, sn: Date.now() }
    favorites.push(favorite)
    saveFavorites(favorites)
    return favorite
  },

  async updateFavorite(sn, payload) {
    const favorites = readFavorites()
    const index = favorites.findIndex((favorite) => favorite.sn === Number(sn))
    if (index === -1) throw new Error('找不到要修改的喜好紀錄')
    favorites[index] = { ...favorites[index], ...payload }
    saveFavorites(favorites)
    return favorites[index]
  },

  async deleteFavorite(sn) {
    const favorites = readFavorites()
    const remaining = favorites.filter((favorite) => favorite.sn !== Number(sn))
    if (remaining.length === favorites.length) throw new Error('找不到要刪除的喜好紀錄')
    saveFavorites(remaining)
  },
}
