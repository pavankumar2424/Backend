import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { TransferPage } from '../App'
import { accountApi } from '../api/accountApi'
import { beneficiaryApi } from '../api/beneficiaryApi'
import { transactionApi } from '../api/transactionApi'

function renderTransferPage() {
  const queryClient=new QueryClient({defaultOptions:{queries:{retry:false}}})
  return render(<QueryClientProvider client={queryClient}><MemoryRouter><TransferPage/></MemoryRouter></QueryClientProvider>)
}

function mockTransferOptions() {
  vi.spyOn(accountApi,'mine').mockResolvedValue({data:{content:[{
    id:7,accountType:'SAVINGS',accountNumber:'123456789012',currency:'INR',status:'ACTIVE',
  }]}})
  vi.spyOn(beneficiaryApi,'list').mockResolvedValue({data:[{
    beneficiaryId:'beneficiary-1',beneficiaryName:'Asha Kumar',maskedAccountNumber:'••••6789',
    bankName:'NOVA Bank',ifscCode:'NOVA0001234',eligibleForTransfer:true,
  }]})
}

afterEach(()=>{cleanup();vi.restoreAllMocks()})

describe('TransferPage',()=>{
  it('reviews transfer details and submits the expected transfer request',async()=>{
    mockTransferOptions()
    const transfer=vi.spyOn(transactionApi,'transfer').mockResolvedValue({data:{
      transactionId:'transaction-123',status:'RECEIVED',reference:'TXN-123',amount:2500,currency:'INR',
    }})
    renderTransferPage()

    fireEvent.change(await screen.findByLabelText('Source account'),{target:{value:'7'}})
    fireEvent.change(screen.getByLabelText('Beneficiary'),{target:{value:'beneficiary-1'}})
    fireEvent.change(screen.getByLabelText('Amount (INR)'),{target:{value:'2500'}})
    fireEvent.change(screen.getByLabelText('Purpose (optional)'),{target:{value:'Rent'}})
    fireEvent.click(screen.getByRole('button',{name:'Review transfer'}))

    expect(await screen.findByText('Review and confirm')).toBeInTheDocument()
    expect(screen.getByText('Asha Kumar • ••••6789')).toBeInTheDocument()
    expect(screen.getByText('Rent')).toBeInTheDocument()
    fireEvent.click(screen.getByRole('button',{name:'Confirm transfer'}))

    await waitFor(()=>expect(transfer).toHaveBeenCalledOnce())
    expect(transfer).toHaveBeenCalledWith({
      sourceAccountId:'7',beneficiaryId:'beneficiary-1',amount:2500,currency:'INR',remarks:'Rent',
    },expect.any(String))
    expect(await screen.findByText('Transfer status: RECEIVED')).toBeInTheDocument()
  })

  it('reuses the same idempotency key when retrying a failed request',async()=>{
    mockTransferOptions()
    const transfer=vi.spyOn(transactionApi,'transfer')
      .mockRejectedValueOnce({response:{data:{message:'Request timed out'}}})
      .mockResolvedValueOnce({data:{transactionId:'transaction-456',status:'RECEIVED',reference:'TXN-456',amount:10,currency:'INR'}})
    renderTransferPage()

    fireEvent.change(await screen.findByLabelText('Source account'),{target:{value:'7'}})
    fireEvent.change(screen.getByLabelText('Beneficiary'),{target:{value:'beneficiary-1'}})
    fireEvent.change(screen.getByLabelText('Amount (INR)'),{target:{value:'10'}})
    fireEvent.click(screen.getByRole('button',{name:'Review transfer'}))
    fireEvent.click(await screen.findByRole('button',{name:'Confirm transfer'}))

    fireEvent.click(await screen.findByRole('button',{name:'Retry transfer'}))
    await waitFor(()=>expect(transfer).toHaveBeenCalledTimes(2))
    expect(transfer.mock.calls[0][1]).toBe(transfer.mock.calls[1][1])
    expect(await screen.findByText('Transfer status: RECEIVED')).toBeInTheDocument()
  })
})
