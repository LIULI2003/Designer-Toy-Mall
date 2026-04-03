import { get } from '@/utils/request'

export function getBannerList() {
  return get('/banners')
}
