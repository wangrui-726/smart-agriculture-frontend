import { createProdMockServer } from 'vite-plugin-mock/client'
import authMock from './auth'
import boardMock from './board'
import systemMock from './system'
import traceMock from './trace'
import reportMock from './report'
import gisMock from './gis'
import iotMock from './iot'
import screenMock from './screen'
import h5Mock from './h5'
import farmMock from './farm'
import iotManageMock from './iotManage'
import systemAccountMock from './systemAccount'
import mobileMock from './mobile'
import boardHomeMock from './boardHome'

export async function setupProdMockServer() {
  await createProdMockServer([
    ...authMock,
    ...boardMock,
    ...systemMock,
    ...traceMock,
    ...reportMock,
    ...gisMock,
    ...iotMock,
    ...screenMock,
    ...h5Mock,
    ...farmMock,
    ...iotManageMock,
    ...systemAccountMock,
    ...mobileMock,
    ...boardHomeMock
  ])
}
