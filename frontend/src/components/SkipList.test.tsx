import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { SkipList } from '../components/SkipList'

describe('SkipList', () => {
  it('explains each skipped stop', () => {
    render(
      <SkipList
        skipped={[
          {
            candidateId: 'place:1',
            name: 'Howth Harbour',
            reason: 'TOO_FAR',
            detail: 'Walking from the start would take 180 minutes',
          },
        ]}
      />,
    )
    expect(screen.getByText(/Howth Harbour/)).toBeInTheDocument()
    expect(screen.getByText(/Too far to walk/)).toBeInTheDocument()
  })
})
