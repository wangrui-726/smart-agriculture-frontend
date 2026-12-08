import { ok, fail } from './_utils'
import { h5StartData, ensureTraceRecord } from './data/h5'

function nowStamp() {
  const pad = (value) => String(value).padStart(2, '0')
  const now = new Date()
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}`
}

function buildVerifyView(record) {
  return {
    code: record.code,
    batchNo: record.batchNo,
    crop: record.crop,
    verifyCode: record.verify.verifyCode,
    scanCount: record.verify.scanCount,
    firstScanAt: record.verify.firstScanAt,
    lastScanAt: record.verify.lastScanAt,
    records: record.verify.records,
    conclusion: record.report.conclusion,
    conclusionText: record.report.conclusionText
  }
}

export default [
  {
    url: '/api/h5/trace/start',
    method: 'get',
    response: () => ok(h5StartData)
  },
  {
    url: '/api/h5/trace/detail',
    method: 'get',
    response: ({ query }) => {
      const record = ensureTraceRecord(query.code)
      if (!record) return fail('未查询到该溯源码对应的产品档案，请核对后重试', 404)
      return ok(record)
    }
  },
  {
    url: '/api/h5/trace/report',
    method: 'get',
    response: ({ query }) => {
      const record = ensureTraceRecord(query.code)
      if (!record) return fail('未查询到该溯源码对应的检测报告', 404)
      return ok(record.report)
    }
  },
  {
    url: '/api/h5/trace/verify',
    method: 'get',
    response: ({ query }) => {
      const record = ensureTraceRecord(query.code)
      if (!record) return fail('未查询到该溯源码的防伪信息', 404)
      return ok(buildVerifyView(record))
    }
  },
  {
    url: '/api/h5/trace/verify',
    method: 'post',
    response: ({ body }) => {
      const record = ensureTraceRecord(body?.code)
      if (!record) return fail('未查询到该溯源码的防伪信息', 404)
      const inputCode = String(body?.verifyCode || '').trim().toUpperCase()
      if (!inputCode) return fail('请输入包装上的防伪码')

      const valid = inputCode === record.verify.verifyCode
      let message = '该产品为正品，防伪码校验通过'
      if (!valid) {
        message = '防伪码与产品档案不匹配，请核对包装后重试'
      } else {
        record.verify.scanCount += 1
        const stamp = nowStamp()
        record.verify.lastScanAt = stamp
        record.verify.records.unshift({
          time: stamp,
          city: '本机查询',
          channel: '防伪码校验',
          result: 'valid'
        })
        const sample = h5StartData.samples.find((item) => item.code === record.code)
        if (sample) sample.scanCount = record.verify.scanCount
        h5StartData.stats.totalScans += 1
      }

      return ok(
        {
          valid,
          message,
          code: record.code,
          batchNo: record.batchNo,
          crop: record.crop,
          verifyCode: record.verify.verifyCode,
          scanCount: record.verify.scanCount,
          firstScanAt: record.verify.firstScanAt,
          lastScanAt: record.verify.lastScanAt,
          records: record.verify.records
        },
        message
      )
    }
  }
]
