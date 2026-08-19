import { groupSkips } from '../api/skipGroups'
import type { PlanSkip } from '../api/types'

type Props = {
  skipped: PlanSkip[]
  keptCount: number
  visitIds?: Set<string>
}

export function SkipList({ skipped, keptCount, visitIds }: Props) {
  if (skipped.length === 0) {
    return null
  }
  const fromList = visitIds && visitIds.size > 0
    ? skipped.filter((item) => visitIds.has(item.candidateId))
    : []
  const rest = fromList.length > 0
    ? skipped.filter((item) => !visitIds?.has(item.candidateId))
    : skipped
  const groups = groupSkips(rest)
  return (
    <div className="skip-block">
      {fromList.length > 0 ? (
        <div className="visit-missed">
          <h3>From your visit list</h3>
          {fromList.map((item) => (
            <p key={item.candidateId}>
              {item.name} — {item.detail || item.reason}
            </p>
          ))}
        </div>
      ) : null}
      {rest.length > 0 ? (
        <details className="skip-prose">
          <summary>Other catalogue places ({rest.length})</summary>
          {keptCount > 0 ? (
            <p className="muted">These did not make the numbered days.</p>
          ) : null}
          {groups.map((group) => (
            <p key={group.heading}>{group.heading}</p>
          ))}
        </details>
      ) : null}
    </div>
  )
}
