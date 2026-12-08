const BASE_DATE = new Date(2026, 10, 5)
const TENANT_FARM = {
  tenant001: {
    prefix: 'A 区',
    crops: ['番茄', '黄瓜', '草莓', '生菜'],
    institutions: ['省农科院检测中心', '市农产品质量检测站', '绿检第三方检测']
  },
  tenant002: {
    prefix: '绿野',
    crops: ['黄瓜', '番茄', '辣椒'],
    institutions: ['市农产品质量检测站', '绿检第三方检测']
  },
  tenant003: {
    prefix: '云岭',
    crops: ['生菜', '草莓', '水稻'],
    institutions: ['省农科院检测中心', '绿检第三方检测']
  }
}

const BATCH_STATUS = ['active', 'pending', 'closed']
const REPORT_CONCLUSION = ['qualified', 'qualified', 'unqualified', 'pending']

function pad(value, length = 2) {
  return String(value).padStart(length, '0')
}

function shiftDate(offset) {
  const date = new Date(BASE_DATE)
  date.setDate(date.getDate() - offset)
  return date
}

function formatDate(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function compactDate(date) {
  return `${date.getFullYear()}${pad(date.getMonth() + 1)}${pad(date.getDate())}`
}

function buildBatchRows() {
  return Object.entries(TENANT_FARM).flatMap(([tenantId, farm]) =>
    Array.from({ length: 18 }, (_, index) => {
      const harvest = shiftDate(index)
      const status = BATCH_STATUS[index % BATCH_STATUS.length]
      const quantity = 120 + ((index * 23) % 280)
      return {
        id: `B-${tenantId}-${pad(index + 1)}`,
        tenantId,
        batchNo: `H-${compactDate(harvest)}-${pad(index + 1)}`,
        crop: farm.crops[index % farm.crops.length],
        plotName: `${farm.prefix} ${(index % 6) + 1} 号棚`,
        harvestDate: formatDate(harvest),
        quantity,
        unit: farm.crops[index % farm.crops.length] === '水稻' ? '吨' : 'kg',
        traceCodeCount: status === 'active' ? Math.round(quantity / 5) : status === 'closed' ? Math.round(quantity / 6) : 0,
        status,
        operator: ['张大山', '李秀兰', '赵铁柱'][index % 3],
        createdAt: `${formatDate(harvest)} 09:${pad((index * 7) % 60)}`
      }
    })
  )
}

function buildReportRows(batches) {
  return batches.slice(0, 15).flatMap((batch) => {
    const farm = TENANT_FARM[batch.tenantId]
    const index = Number(batch.id.slice(-2)) - 1
    const reportDate = shiftDate(index - 1)
    return {
      id: `R-${batch.tenantId}-${pad(index + 1)}`,
      tenantId: batch.tenantId,
      reportNo: `R-${compactDate(reportDate)}-${pad(index + 1, 3)}`,
      batchNo: batch.batchNo,
      crop: batch.crop,
      institution: farm.institutions[index % farm.institutions.length],
      inspector: ['陈建国', '周敏', '周涛'][index % 3],
      conclusion: REPORT_CONCLUSION[index % REPORT_CONCLUSION.length],
      reportDate: formatDate(reportDate),
      items: [
        { name: '毒死蜱', result: index % 4 === 2 ? '0.086' : '0.012', limit: '≤ 0.05', unit: 'mg/kg' },
        { name: '克百威', result: '0.008', limit: '≤ 0.02', unit: 'mg/kg' },
        { name: '铅（Pb）', result: '0.021', limit: '≤ 0.1', unit: 'mg/kg' }
      ]
    }
  })
}

export const traceBatches = buildBatchRows()
export const traceReports = buildReportRows(traceBatches)
