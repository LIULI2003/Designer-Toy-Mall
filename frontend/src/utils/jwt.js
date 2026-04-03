export function parseJWT(token) {
  try {
    const base64Url = token.split('.')[1]
    if (!base64Url) {
      return null
    }
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    )
    return JSON.parse(jsonPayload)
  } catch (e) {
    console.error('JWT parse error:', e)
    return null
  }
}

export function isTokenExpired(token) {
  try {
    const payload = parseJWT(token)
    if (!payload) {
      return true
    }
    if (!payload.exp) {
      return true
    }
    const currentTime = Date.now()
    const expTime = payload.exp * 1000
    return currentTime >= expTime
  } catch (e) {
    console.error('Token expiry check error:', e)
    return true
  }
}

export function getTokenExpireTime(token) {
  const payload = parseJWT(token)
  if (!payload || !payload.exp) {
    return null
  }
  return new Date(payload.exp * 1000)
}