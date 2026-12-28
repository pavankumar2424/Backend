import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it, vi } from 'vitest'
import { AccountsPage, ProfilePage } from '../App'
import { accountApi } from '../api/accountApi'
import { customerApi } from '../api/customerApi'

vi.mock('../context/AuthContext', () => ({ useAuth: () => ({ user: { email: 'ravi@example.com' } }) }))

describe('ProfilePage', () => {
  it('creates a profile when the customer has none', async () => {
    vi.spyOn(customerApi, 'me').mockRejectedValue({ response: { status: 404 } })
    const create = vi.spyOn(customerApi, 'create').mockResolvedValue({ data: { firstName: 'Ravi' } })
    render(<QueryClientProvider client={new QueryClient()}><ProfilePage /></QueryClientProvider>)

    await screen.findByText('Create your profile')
    const values = {
      'First name': 'Ravi', 'Last name': 'Kumar', 'Date of birth': '1995-05-10', 'Mobile number': '9876543210',
      'Address line 1': '1 Main Road', City: 'Pune', State: 'Maharashtra', 'Postal code': '411001',
    }
    for (const [label, value] of Object.entries(values)) fireEvent.change(screen.getByLabelText(label), { target: { value } })
    fireEvent.click(screen.getByRole('button', { name: 'Create profile' }))

    await waitFor(() => expect(create).toHaveBeenCalledWith(expect.objectContaining({
      email: 'ravi@example.com',
      addresses: [expect.objectContaining({ postalCode: '411001', primaryAddress: true })],
    })))
    expect(await screen.findByText('My Profile')).toBeInTheDocument()
  })
})

describe('AccountsPage', () => {
  it('asks for a profile instead of loading accounts when the customer has none', async () => {
    vi.spyOn(customerApi, 'me').mockRejectedValue({ response: { status: 404 } })
    const mine = vi.spyOn(accountApi, 'mine')
    render(<QueryClientProvider client={new QueryClient()}><MemoryRouter><AccountsPage /></MemoryRouter></QueryClientProvider>)

    expect(await screen.findByRole('button', { name: 'Create profile' })).toBeInTheDocument()
    expect(mine).not.toHaveBeenCalled()
  })
})
