import { beforeEach, describe, expect, it } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { AuthProvider } from '../context/AuthContext'
import Register from './Register'

describe('Register', () => {
  beforeEach(() => localStorage.clear())

  it('renders public registration without an elevated role selector', () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <Register />
        </AuthProvider>
      </MemoryRouter>,
    )

    expect(screen.getByText('Create your workspace account')).toBeInTheDocument()
    expect(screen.queryByText('Team role')).not.toBeInTheDocument()
    expect(screen.queryByRole('combobox')).not.toBeInTheDocument()
    expect(screen.getByText(/start with Developer access/i)).toBeInTheDocument()
  })
})
