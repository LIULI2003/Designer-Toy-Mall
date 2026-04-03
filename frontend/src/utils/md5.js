import md5 from 'js-md5'

export function encryptPassword(password) {
  return md5(password)
}
