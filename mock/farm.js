import { ok, fail } from './_utils'
import {
  farmPlans,
  farmLedgers,
  farmInputs,
  farmHarvests,
  checkinStartPhoto,
  checkinFinishPhoto
} from './data/farm'

const pad = (value) => String(value).padStart(2, '0')

function todayKey() {
  const date = new Date()
  return `${date.getFullYear()}${pad(date.getMonth() + 1)}${pad(date.getDate())}`
}

function formatNow() {
  const date = new Date()
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

export default [
  {
    url: '/api/farm/plans',
    method: 'get',
    response: ({ query }) => {
      const keyword = String(query.keyword || '').trim()
      const status = query.status || ''
      const list = farmPlans.filter((item) => {
        const matchKeyword =
          !keyword ||
          item.orderNo.includes(keyword) ||
          item.content.includes(keyword) ||
          item.owner.includes(keyword) ||
          item.plot.includes(keyword)
        return matchKeyword && (!status || item.status === status)
      })
      return ok({ list })
    }
  },
  {
    url: '/api/farm/plans',
    method: 'post',
    response: ({ body }) => {
      const plot = String(body?.plot || '').trim()
      const content = String(body?.content || '').trim()
      const owner = String(body?.owner || '').trim()
      const deadline = String(body?.deadline || '').trim()
      if (!plot || !content || !owner || !deadline) return fail('作业地块、工单内容、负责人与完成期限均不能为空')

      const dateText = todayKey()
      const seq = farmPlans.filter((item) => item.orderNo.startsWith(`WO${dateText}`)).length + 1
      const record = {
        id: Date.now(),
        orderNo: `WO${dateText}${String(seq).padStart(3, '0')}`,
        plot,
        content,
        owner,
        deadline,
        priority: body?.priority || '中',
        status: '待派发'
      }
      farmPlans.unshift(record)
      return ok(record, '新建工单成功')
    }
  },
  {
    url: '/api/farm/plans/dispatch',
    method: 'put',
    response: ({ body }) => {
      const record = farmPlans.find((item) => item.id === body?.id)
      if (!record) return fail('工单不存在', 404)
      const owner = String(body?.owner || '').trim()
      if (!owner) return fail('请选择负责人')
      record.owner = owner
      record.status = '进行中'
      return ok(record, `工单已派发给「${owner}」`)
    }
  },
  {
    url: '/api/farm/plans/checkins',
    method: 'get',
    response: ({ query }) => {
      const record = farmPlans.find((item) => item.id === Number(query.id))
      if (!record) return fail('工单不存在', 404)
      const list = [
        {
          id: 1,
          time: `${record.deadline} 08:42`,
          owner: record.owner,
          location: record.plot,
          note: '到场打卡，开始作业',
          photo: checkinStartPhoto
        },
        {
          id: 2,
          time: `${record.deadline} 16:20`,
          owner: record.owner,
          location: record.plot,
          note: '作业完成，拍照留档',
          photo: checkinFinishPhoto
        }
      ]
      return ok({ list })
    }
  },
  {
    url: '/api/farm/ledgers',
    method: 'get',
    response: ({ query }) => {
      const type = query.type || ''
      const operator = String(query.operator || '').trim()
      const startDate = query.startDate || ''
      const endDate = query.endDate || ''
      const list = farmLedgers.filter((item) => {
        const matchType = !type || item.type === type
        const matchOperator = !operator || item.operator.includes(operator)
        const day = item.time.slice(0, 10)
        const matchDate = (!startDate || day >= startDate) && (!endDate || day <= endDate)
        return matchType && matchOperator && matchDate
      })
      return ok({ list })
    }
  },
  {
    url: '/api/farm/inputs',
    method: 'get',
    response: () => ok({ list: farmInputs })
  },
  {
    url: '/api/farm/inputs/inbound',
    method: 'post',
    response: ({ body }) => {
      const record = farmInputs.find((item) => item.id === body?.id)
      if (!record) return fail('农资不存在', 404)
      const quantity = Number(body?.quantity)
      if (!Number.isFinite(quantity) || quantity <= 0) return fail('入库数量必须大于 0')
      record.quantity += quantity
      return ok(record, `${record.name} 入库 ${quantity} ${record.unit}`)
    }
  },
  {
    url: '/api/farm/inputs/outbound',
    method: 'post',
    response: ({ body }) => {
      const record = farmInputs.find((item) => item.id === body?.id)
      if (!record) return fail('农资不存在', 404)
      const quantity = Number(body?.quantity)
      if (!Number.isFinite(quantity) || quantity <= 0) return fail('出库数量必须大于 0')
      if (quantity > record.quantity) {
        return fail(`出库数量不能超过当前库存 ${record.quantity} ${record.unit}`)
      }
      record.quantity -= quantity
      return ok(record, `${record.name} 出库 ${quantity} ${record.unit}`)
    }
  },
  {
    url: '/api/farm/inputs/stocktake',
    method: 'post',
    response: ({ body }) => {
      const rows = Array.isArray(body?.rows) ? body.rows : []
      if (!rows.length) return fail('盘点数据不能为空')
      let changed = 0
      rows.forEach((row) => {
        const record = farmInputs.find((item) => item.id === row?.id)
        if (!record) return
        const actual = Number(row?.actualQuantity)
        if (!Number.isFinite(actual) || actual < 0) return
        if (actual !== record.quantity) {
          record.quantity = actual
          changed += 1
        }
      })
      return ok({ changed }, changed ? `盘点完成，已调整 ${changed} 项农资库存` : '盘点完成，账实一致')
    }
  },
  {
    url: '/api/farm/harvests',
    method: 'get',
    response: ({ query }) => {
      const crop = String(query.crop || '').trim()
      const plot = String(query.plot || '').trim()
      const startDate = query.startDate || ''
      const endDate = query.endDate || ''
      const list = farmHarvests.filter((item) => {
        const matchCrop = !crop || item.crop.includes(crop)
        const matchPlot = !plot || item.plot.includes(plot)
        const day = item.time.slice(0, 10)
        const matchDate = (!startDate || day >= startDate) && (!endDate || day <= endDate)
        return matchCrop && matchPlot && matchDate
      })
      return ok({ list })
    }
  },
  {
    url: '/api/farm/harvests',
    method: 'post',
    response: ({ body }) => {
      const batchNo = String(body?.batchNo || '').trim()
      const crop = String(body?.crop || '').trim()
      const plot = String(body?.plot || '').trim()
      const operator = String(body?.operator || '').trim()
      const time = String(body?.time || '').trim()
      const weight = Number(body?.weight)
      if (!batchNo || !crop || !plot || !operator || !time) return fail('采收批次信息不完整')
      if (!Number.isFinite(weight) || weight <= 0) return fail('采收重量必须大于 0')
      if (farmHarvests.some((item) => item.batchNo === batchNo)) return fail('该批次号已存在')

      const record = {
        id: Date.now(),
        batchNo,
        crop,
        plot,
        weight,
        grade: body?.grade || 'A',
        operator,
        time,
        createdAt: formatNow()
      }
      farmHarvests.unshift(record)
      return ok(record, '采收批次登记成功')
    }
  }
]
