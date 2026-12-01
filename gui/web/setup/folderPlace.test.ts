import assert from 'node:assert/strict'
import {test} from 'node:test'
import {folderName, isDriveRoot, muviInside, placeFor} from './folderPlace'

const filled = {exists: true, empty: false, isMuviFolder: false}
const empty = {exists: true, empty: true, isMuviFolder: false}
const muvi = {exists: true, empty: false, isMuviFolder: true}

test('a drive root gets a Muvi folder inside it, empty or not', () => {
  assert.equal(placeFor('F:\\', filled), 'F:\\Muvi')
  assert.equal(placeFor('F:\\', empty), 'F:\\Muvi')
  assert.equal(placeFor('F:', empty), 'F:\\Muvi')
  assert.equal(placeFor('\\\\nas\\media', filled), '\\\\nas\\media\\Muvi')
  assert.equal(placeFor('/', filled), '/Muvi')
})

test('a folder with other files gets a Muvi folder inside it', () => {
  assert.equal(placeFor('D:\\Media', filled), 'D:\\Media\\Muvi')
  assert.equal(placeFor('D:\\Media\\', filled), 'D:\\Media\\Muvi')
  assert.equal(placeFor('/home/me/Music', filled), '/home/me/Music/Muvi')
})

test('a folder named Muvi and an existing Muvi folder are used as they are; an empty folder gets one inside it too', () => {
  assert.equal(placeFor('F:\\Muvi', filled), 'F:\\Muvi')
  assert.equal(placeFor('F:\\muvi', empty), 'F:\\muvi')
  assert.equal(placeFor('E:\\Backup\\Library', muvi), 'E:\\Backup\\Library')
  assert.equal(placeFor('D:\\New folder', empty), 'D:\\New folder\\Muvi')
  assert.equal(placeFor('F:\\test', empty), 'F:\\test\\Muvi')
})

test('path helpers', () => {
  assert.equal(folderName('C:\\Users\\you\\Muvi\\'), 'Muvi')
  assert.equal(folderName('C:\\'), '')
  assert.equal(isDriveRoot('C:\\'), true)
  assert.equal(isDriveRoot('C:\\Music'), false)
  assert.equal(isDriveRoot('\\\\nas\\media\\'), true)
  assert.equal(isDriveRoot('\\\\nas\\media\\music'), false)
  assert.equal(muviInside('C:\\'), 'C:\\Muvi')
})
