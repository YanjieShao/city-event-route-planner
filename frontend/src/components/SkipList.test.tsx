import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { SkipList } from '../components/SkipList'

describe('SkipList', () => {
  it('groups the same skip reason into one sentence', () => {
    render(
      <SkipList
        keptCount={5}
        skipped={[
          {
            candidateId: 'place:1',
            name: 'Dublinia',
            reason: 'LOWER_PRIORITY',
            detail: 'Left out so higher-priority stops could fit',
            category: 'MUSEUM',
          },
          {
            candidateId: 'place:2',
            name: 'EPIC',
            reason: 'LOWER_PRIORITY',
            detail: 'Left out so higher-priority stops could fit',
            category: 'MUSEUM',
          },
        ]}
      />,
    )
    expect(screen.getByText(/these museums were left out: Dublinia, EPIC/i)).toBeInTheDocument()
    expect(screen.queryByText(/Dublinia —/)).not.toBeInTheDocument()
  })

  it('keeps visit-list misses visible', () => {
    render(
      <SkipList
        keptCount={3}
        visitIds={new Set(['event:9'])}
        skipped={[
          {
            candidateId: 'event:9',
            name: 'Docklands lunch market',
            reason: 'CLOSED',
            detail: 'Closed during the stay',
            category: 'FOOD',
          },
          {
            candidateId: 'place:1',
            name: 'Dublinia',
            reason: 'LOWER_PRIORITY',
            detail: 'Left out so higher-priority stops could fit',
            category: 'MUSEUM',
          },
        ]}
      />,
    )
    expect(screen.getByText(/from your visit list/i)).toBeInTheDocument()
    expect(screen.getByText(/docklands lunch market/i)).toBeInTheDocument()
  })
})
