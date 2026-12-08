import * as XLSX from 'xlsx'

export const exportToCsv = (filename, headers, rows) => {
  const csv = `﻿${[headers, ...rows].map((row) => row.join(',')).join('\n')}`
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  downloadBlob(blob, filename)
}

export const exportToExcel = (filename, headers, rows, sheetName = '数据明细') => {
  const worksheet = XLSX.utils.aoa_to_sheet([headers, ...rows])
  // 依据列内容宽度（中文按 2 字符宽计）自适应列宽
  worksheet['!cols'] = headers.map((header, colIndex) => {
    const maxLength = [header, ...rows.map((row) => row[colIndex])].reduce((max, cell) => {
      const text = cell == null ? '' : String(cell)
      const width = Array.from(text).reduce((sum, ch) => sum + (ch.charCodeAt(0) > 255 ? 2 : 1), 0)
      return Math.max(max, width)
    }, 0)
    return { wch: Math.min(Math.max(maxLength + 4, 10), 60) }
  })

  const workbook = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(workbook, worksheet, sheetName)
  XLSX.writeFile(workbook, filename)
}

// 打开打印预览窗口生成 PDF（浏览器「另存为 PDF」），中文排版由浏览器渲染保证
export const printReport = ({ title, subtitle = '', meta = [], headers = [], rows = [] }) => {
  const printWindow = window.open('', '_blank', 'width=960,height=720')
  if (!printWindow) return false

  const escapeHtml = (value) =>
    String(value ?? '')
      .replaceAll('&', '&amp;')
      .replaceAll('<', '&lt;')
      .replaceAll('>', '&gt;')

  const metaHtml = meta
    .map((item) => `<div class="meta-item"><span>${escapeHtml(item.label)}</span><b>${escapeHtml(item.value)}</b></div>`)
    .join('')
  const headHtml = headers.map((header) => `<th>${escapeHtml(header)}</th>`).join('')
  const bodyHtml = rows
    .map((row) => `<tr>${row.map((cell) => `<td>${escapeHtml(cell)}</td>`).join('')}</tr>`)
    .join('')

  printWindow.document.write(`<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="utf-8" />
  <title>${escapeHtml(title)}</title>
  <style>
    * { box-sizing: border-box; }
    body { margin: 0; padding: 36px 40px; color: #16233a; font-family: "PingFang SC", "Microsoft YaHei", sans-serif; }
    .report-head { display: flex; align-items: flex-end; justify-content: space-between; padding-bottom: 14px; border-bottom: 3px solid #16a75c; }
    h1 { margin: 0; font-size: 24px; letter-spacing: 1px; }
    .report-head span { color: #8a99ad; font-size: 13px; }
    .subtitle { margin: 10px 0 0; color: #5a6b85; font-size: 13px; }
    .meta-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; margin: 18px 0 22px; }
    .meta-item { padding: 10px 14px; background: #f6faf7; border: 1px solid #e3ece6; border-radius: 8px; font-size: 13px; }
    .meta-item span { display: block; color: #8a99ad; font-size: 12px; margin-bottom: 4px; }
    .meta-item b { color: #16233a; }
    table { width: 100%; border-collapse: collapse; font-size: 13px; }
    th { background: #16a75c; color: #ffffff; font-weight: 600; }
    th, td { padding: 9px 12px; border: 1px solid #d8e6dc; text-align: left; }
    tbody tr:nth-child(even) { background: #f6faf7; }
    .report-foot { margin-top: 26px; padding-top: 12px; border-top: 1px dashed #d8e6dc; color: #8a99ad; font-size: 12px; display: flex; justify-content: space-between; }
    @media print { body { padding: 0; } }
  </style>
</head>
<body>
  <div class="report-head">
    <h1>${escapeHtml(title)}</h1>
    <span>智慧农业综合管理平台</span>
  </div>
  ${subtitle ? `<p class="subtitle">${escapeHtml(subtitle)}</p>` : ''}
  <div class="meta-grid">${metaHtml}</div>
  <table>
    <thead><tr>${headHtml}</tr></thead>
    <tbody>${bodyHtml}</tbody>
  </table>
  <div class="report-foot">
    <span>本报表由系统自动生成，数据来源于平台 Mock 演示数据</span>
    <span>打印时间：${new Date().toLocaleString('zh-CN', { hour12: false })}</span>
  </div>
</body>
</html>`)
  printWindow.document.close()
  printWindow.focus()
  printWindow.onload = () => printWindow.print()
  return true
}

const downloadBlob = (blob, filename) => {
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')

  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
}
