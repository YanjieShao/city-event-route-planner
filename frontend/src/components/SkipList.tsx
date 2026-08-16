import { skipReasonLabel } from '../api/skipReasons'
import type { PlanSkip } from '../api/types'

export function SkipList({ skipped }: { skipped: PlanSkip[] }) {
  if (skipped.length === 0) {
    return <p className="muted">Nothing was left out.</p>
  }
  return (
    <ul className="skip-list">
      {skipped.map((skip) => (
        <li key={skip.candidateId}>
          <strong>{skip.name}</strong> — {skipReasonLabel(skip.reason)}. {skip.detail}
        </li>
      ))}
    </ul>
  )
}
