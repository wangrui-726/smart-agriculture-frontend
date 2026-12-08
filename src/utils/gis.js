// GIS 坐标统一使用 0-100 的归一化平面，映射到 200m × 200m 的园区范围
const MAP_SIZE = 200
const AREA_PER_UNIT = (MAP_SIZE * MAP_SIZE) / (100 * 100)
const MU_PER_SQUARE_METER = 1 / 666.67

export function toPointsAttr(points = []) {
  return points.map((point) => `${point[0]},${point[1]}`).join(' ')
}

export function polygonArea(points = []) {
  if (points.length < 3) return 0
  let total = 0
  for (let index = 0; index < points.length; index += 1) {
    const current = points[index]
    const next = points[(index + 1) % points.length]
    total += current[0] * next[1] - next[0] * current[1]
  }
  return Math.abs(total) / 2
}

export function areaInMu(points = []) {
  return Number((polygonArea(points) * AREA_PER_UNIT * MU_PER_SQUARE_METER).toFixed(1))
}

export function centroid(points = []) {
  if (!points.length) return [0, 0]
  const sum = points.reduce(
    (acc, point) => [acc[0] + point[0], acc[1] + point[1]],
    [0, 0]
  )
  return [Number((sum[0] / points.length).toFixed(1)), Number((sum[1] / points.length).toFixed(1))]
}

export function isPolygonValid(points = []) {
  return Array.isArray(points) && points.length >= 3 && polygonArea(points) > 0
}
