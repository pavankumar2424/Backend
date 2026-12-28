import { Navigate, Route, Routes, useNavigate, useParams } from 'react-router-dom'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Eye, EyeOff, Landmark, Plus, Send, ShieldCheck } from 'lucide-react'
import { toast } from 'sonner'
import { useAuth } from './context/AuthContext'
import AppLayout from './components/layout/AppLayout'
import PageHeader from './components/common/PageHeader'
import { Loading, ErrorAlert, EmptyState, Pagination } from './components/common/UI'
import { authApi } from './api/authApi'
import { customerApi } from './api/customerApi'
import { accountApi } from './api/accountApi'
import { kycApi } from './api/kycApi'
import { beneficiaryApi } from './api/beneficiaryApi'
import { transactionApi } from './api/transactionApi'
import { notificationApi } from './api/notificationApi'

function ProtectedRoute({ children }) {
  const { isAuthenticated, loading } = useAuth()
  if (loading) return <Loading label="Restoring session..." />
  return isAuthenticated ? children : <Navigate to="/login" replace />
}
function RoleRoute({ children, roles }) {
  const { user, isAuthenticated } = useAuth()
  if (!isAuthenticated) return <Navigate to="/login" replace />
  return roles.includes(user?.role) ? children : <Navigate to="/dashboard" replace />
}
function PublicLayout({ children }) { return <div className="public-shell">{children}</div> }

const loginSchema = z.object({ email: z.string().email(), password: z.string().min(1) })
export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [show, setShow] = useState(false)
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm({ resolver: zodResolver(loginSchema) })
  const submit = async (values) => { try { await login(values); toast.success('Signed in successfully'); navigate('/dashboard') } catch (e) { toast.error(e.response?.data?.message || 'Unable to sign in') } }
  return <PublicLayout><div className="auth-card"><div className="auth-brand">NOVA <span>BANK</span></div><h1>Welcome back</h1><p>Sign in to manage your banking services</p><form onSubmit={handleSubmit(submit)}><label>Email address<input type="email" {...register('email')} />{errors.email && <small>{errors.email.message}</small>}</label><label>Password<div className="password-field"><input type={show ? 'text' : 'password'} {...register('password')} /><button type="button" onClick={() => setShow(!show)}>{show ? <EyeOff/> : <Eye/>}</button></div>{errors.password && <small>{errors.password.message}</small>}</label><button className="primary full" disabled={isSubmitting}>{isSubmitting ? 'Signing in...' : 'Sign in'}</button></form><div className="auth-links"><button onClick={() => navigate('/register')}>Create an account</button></div></div></PublicLayout>
}

const registerSchema = z.object({ name: z.string().min(2), email: z.string().email(), password: z.string().min(8), confirmPassword: z.string() }).refine((v) => v.password === v.confirmPassword, { path: ['confirmPassword'], message: 'Passwords do not match' })
export function RegisterPage() {
  const navigate = useNavigate()
  const [show, setShow] = useState(false)
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm({ resolver: zodResolver(registerSchema) })
  const submit = async (values) => { try { await authApi.register({ name: values.name, email: values.email, password: values.password }); toast.success('Account created'); navigate('/login') } catch (e) { toast.error(e.response?.data?.message || 'Registration failed') } }
  return <PublicLayout><div className="auth-card wide"><div className="auth-brand">NOVA <span>BANK</span></div><h1>Create your account</h1><form onSubmit={handleSubmit(submit)}><div className="form-grid"><label>Full name<input {...register('name')} />{errors.name && <small>{errors.name.message}</small>}</label><label>Email<input type="email" {...register('email')} />{errors.email && <small>{errors.email.message}</small>}</label><label>Password<div className="password-field"><input type={show ? 'text' : 'password'} {...register('password')} /><button type="button" onClick={() => setShow(!show)}>{show ? <EyeOff/> : <Eye/>}</button></div>{errors.password && <small>{errors.password.message}</small>}</label><label>Confirm password<input type={show ? 'text' : 'password'} {...register('confirmPassword')} />{errors.confirmPassword && <small>{errors.confirmPassword.message}</small>}</label></div><button className="primary full" disabled={isSubmitting}>Create account</button></form><div className="auth-links"><button onClick={() => navigate('/login')}>Already registered? Sign in</button></div></div></PublicLayout>
}

export function DashboardPage() {
  const overview = useQuery({ queryKey: ['overview'], queryFn: async () => (await customerApi.overview()).data })
  const accounts = useQuery({ queryKey: ['accounts', 'dashboard'], queryFn: async () => (await accountApi.mine(0, 20)).data })
  const transactions = useQuery({ queryKey: ['transactions', 'dashboard'], queryFn: async () => (await transactionApi.list()).data })
  const notifications = useQuery({ queryKey: ['notifications', 'dashboard'], queryFn: async () => (await notificationApi.list(0, 5)).data })
  if (overview.isLoading) return <Loading />
  return <><PageHeader title={`Good morning, ${overview.data?.customer?.firstName || 'Customer'}`} subtitle="Here is an overview of your banking activity" /><ErrorAlert error={overview.error}/><div className="stats-grid"><div className="stat-card"><span>Accounts</span><strong>{accounts.data?.totalElements ?? accounts.data?.content?.length ?? 0}</strong></div><div className="stat-card"><span>KYC status</span><strong className={overview.data?.kyc?.approved ? 'success-text' : ''}>{overview.data?.kyc?.approved ? 'Approved' : overview.data?.kyc?.reason || 'Not approved'}</strong></div><div className="stat-card"><span>Unread notifications</span><strong>{notifications.data?.content?.filter((n) => !n.read).length ?? 0}</strong></div></div><div className="section-grid"><section><PageHeader title="My accounts" action={<a className="primary small" href="/accounts">View all</a>}/>{accounts.isLoading ? <Loading/> : accounts.data?.content?.length ? <div className="card-grid">{accounts.data.content.slice(0, 4).map((a) => <div className="account-card" key={a.id}><div><Landmark/><span className="status">{a.status}</span></div><h3>{a.accountType} Account</h3><p>•••• {String(a.accountNumber).slice(-4)}</p><small>{a.currency} • {a.branchCode}</small></div>)}</div> : <EmptyState title="No accounts" text="Open an account to get started."/>}</section><section><PageHeader title="Recent activity"/>{transactions.isLoading ? <Loading/> : Array.isArray(transactions.data) ? <table><tbody>{transactions.data.slice(0,5).map((t) => <tr key={t.transactionId}><td>{t.reference}</td><td>{t.status}</td><td>{t.amount} {t.currency}</td></tr>)}</tbody></table> : <EmptyState title="No transactions" text="Your transactions will appear here."/>}</section></div></>
}

function useCustomerProfile() {
  return useQuery({ queryKey: ['customer-profile'], queryFn: async () => (await customerApi.me()).data, retry: (count, e) => e.response?.status !== 404 && count < 3 })
}

export function AccountsPage() {
  const qc = useQueryClient()
  const navigate = useNavigate()
  const [page, setPage] = useState(0)
  const [open, setOpen] = useState(false)
  const profile = useCustomerProfile()
  const noProfile = profile.error?.response?.status === 404
  // The account service counts lookups of a missing profile as failures and then blocks further calls for a while
  const query = useQuery({ queryKey: ['accounts', page], queryFn: async () => (await accountApi.mine(page, 20)).data, enabled: !profile.isLoading && !noProfile })
  const schema = z.object({ accountType: z.enum(['SAVINGS','CURRENT']), branchCode: z.string().min(1), currency: z.literal('INR'), nominees: z.array(z.object({ fullName:z.string().min(1), relationship:z.string().min(1), dateOfBirth:z.string(), contactNumber:z.string().min(1), sharePercentage:z.coerce.number().min(1).max(100) })).default([]) })
  const form = useForm({ resolver: zodResolver(schema), defaultValues: { accountType:'SAVINGS', branchCode:'MAIN', currency:'INR', nominees:[] } })
  const mutation = useMutation({ mutationFn: accountApi.open, onSuccess: () => { qc.invalidateQueries({queryKey:['accounts']}); setOpen(false); form.reset(); toast.success('Account opened') }, onError: (e) => toast.error(e.response?.data?.message || 'Unable to open account') })
  if (profile.isLoading) return <Loading/>
  if (noProfile) return <><PageHeader title="My Accounts"/><EmptyState title="Create your profile first" text="You need a customer profile before you can open an account."/><button className="primary" onClick={() => navigate('/profile')}>Create profile</button></>
  return <><PageHeader title="My Accounts" action={<button className="primary" onClick={()=>setOpen(true)}><Plus size={17}/> Open account</button>}/><ErrorAlert error={query.error}/>{query.isLoading ? <Loading/> : query.data?.content?.length ? <><div className="card-grid">{query.data.content.map((a)=><div className="account-card" key={a.id}><div><Landmark/><button className="status" onClick={async()=>{await accountApi.get(a.id); window.location.assign(`/accounts/${a.id}`)}}>{a.status}</button></div><h3>{a.accountType} Account</h3><p>•••• {String(a.accountNumber).slice(-4)}</p><small>{a.currency} • {a.branchCode}</small></div>)}</div><Pagination page={page} totalPages={query.data.totalPages} onChange={setPage}/></> : <EmptyState title="No accounts" text="Open your first account."/>}{open && <div className="modal"><form className="modal-card" onSubmit={form.handleSubmit((v)=>mutation.mutate(v))}><h2>Open a bank account</h2><div className="form-grid"><label>Account type<select {...form.register('accountType')}><option>SAVINGS</option><option>CURRENT</option></select></label><label>Branch code<input {...form.register('branchCode')}/></label><label>Currency<input {...form.register('currency')} readOnly/></label></div><div className="modal-actions"><button type="button" className="secondary" onClick={()=>setOpen(false)}>Cancel</button><button className="primary" disabled={mutation.isPending}>Open account</button></div></form></div>}</>
}

export function AccountDetailsPage() {
  const { id } = useParams()
  const account = useQuery({ queryKey:['account',id], queryFn:async()=> (await accountApi.get(id)).data })
  const history = useQuery({ queryKey:['account-history',id], queryFn:async()=> (await accountApi.history(id)).data })
  const qc = useQueryClient()
  const freeze = useMutation({ mutationFn:(reason)=>accountApi.freeze(id,{status:'FROZEN',reason}), onSuccess:()=>{qc.invalidateQueries({queryKey:['account',id]});toast.success('Account frozen')} })
  if(account.isLoading) return <Loading/>
  return <><PageHeader title="Account Details" subtitle={`Account ${account.data?.id || id}`}/><ErrorAlert error={account.error}/>{account.data && <div className="detail-card"><div className="account-card large"><div><Landmark/><span className="status">{account.data.status}</span></div><h2>{account.data.accountType} Account</h2><p>{account.data.accountNumber}</p><small>{account.data.currency} • Opened {new Date(account.data.openedAt).toLocaleDateString()}</small></div>{account.data.status !== 'FROZEN' && <button className="danger" onClick={()=>{const reason=window.prompt('Reason for freezing this account');if(reason)freeze.mutate(reason)}}>Freeze account</button>}</div>}<h2>Status history</h2>{history.isLoading?<Loading/>:<table><thead><tr><th>From</th><th>To</th><th>Reason</th><th>Changed</th></tr></thead><tbody>{history.data?.map((h,i)=><tr key={i}><td>{h.oldStatus}</td><td>{h.newStatus}</td><td>{h.reason}</td><td>{new Date(h.changedAt).toLocaleString()}</td></tr>)}</tbody></table>}</>
}

export function BeneficiariesPage() {
  const qc=useQueryClient()
  const [open,setOpen]=useState(false)
  const query=useQuery({queryKey:['beneficiaries'],queryFn:async()=> (await beneficiaryApi.list()).data})
  const schema=z.object({beneficiaryName:z.string().min(2).max(100),accountNumber:z.string().regex(/^[0-9]{9,18}$/),bankName:z.string().min(1),ifscCode:z.string().regex(/^[A-Z]{4}0[A-Z0-9]{6}$/)})
  const form=useForm({resolver:zodResolver(schema)})
  const mutation=useMutation({mutationFn:beneficiaryApi.create,onSuccess:()=>{qc.invalidateQueries({queryKey:['beneficiaries']});setOpen(false);form.reset();toast.success('Beneficiary added')},onError:(e)=>toast.error(e.response?.data?.message||'Unable to add beneficiary')})
  const deactivate=useMutation({mutationFn:beneficiaryApi.deactivate,onSuccess:()=>qc.invalidateQueries({queryKey:['beneficiaries']})})
  return <><PageHeader title="Beneficiaries" action={<button className="primary" onClick={()=>setOpen(true)}><Plus size={17}/>Add beneficiary</button>}/><ErrorAlert error={query.error}/>{query.isLoading?<Loading/>:query.data?.length?<div className="data-table"><table><thead><tr><th>Name</th><th>Account</th><th>Bank / IFSC</th><th>Status</th><th></th></tr></thead><tbody>{query.data.map((b)=><tr key={b.beneficiaryId}><td>{b.beneficiaryName}</td><td>{b.maskedAccountNumber}</td><td>{b.bankName}<br/><small>{b.ifscCode}</small></td><td><span className="status">{b.status}</span></td><td><button className="danger small" onClick={()=>deactivate.mutate(b.beneficiaryId)}>Deactivate</button></td></tr>)}</tbody></table></div>:<EmptyState title="No beneficiaries" text="Add a beneficiary to make transfers."/>}{open&&<div className="modal"><form className="modal-card" onSubmit={form.handleSubmit(v=>mutation.mutate(v))}><h2>Add beneficiary</h2><div className="form-grid"><label>Name<input {...form.register('beneficiaryName')}/>{form.formState.errors.beneficiaryName&&<small>{form.formState.errors.beneficiaryName.message}</small>}</label><label>Account number<input inputMode="numeric" {...form.register('accountNumber')}/></label><label>Bank name<input {...form.register('bankName')}/></label><label>IFSC code<input {...form.register('ifscCode')}/></label></div><div className="modal-actions"><button type="button" className="secondary" onClick={()=>setOpen(false)}>Cancel</button><button className="primary" disabled={mutation.isPending}>Add beneficiary</button></div></form></div>}</>
}

export function KycPage() {
  const qc=useQueryClient()
  const mine=useQuery({queryKey:['kyc-mine'],queryFn:async()=> (await kycApi.mine()).data})
  const schema=z.object({documentCategory:z.string().min(1).max(40).regex(/^[A-Za-z0-9 _-]+$/),trainingFilename:z.string().min(1).max(120).regex(/^[A-Za-z0-9._ -]+$/),attested:z.boolean(),submit:z.boolean()})
  const form=useForm({resolver:zodResolver(schema),defaultValues:{documentCategory:'Identity',trainingFilename:'training-document.pdf',attested:false,submit:true}})
  const mutation=useMutation({mutationFn:(v)=>kycApi.create(v),onSuccess:()=>{qc.invalidateQueries({queryKey:['kyc-mine']});toast.success('KYC application submitted')},onError:(e)=>toast.error(e.response?.data?.message||'Unable to submit KYC')})
  return (
    <>
      <PageHeader title="KYC Verification"/>
      {mine.isLoading ? <Loading/> : (
        <>
          <div className="card-grid">
            {mine.data?.map((k) => (
              <div className="detail-card" key={k.applicationId}>
                <span className="status">{k.status}</span>
                <h3>{k.documentCategory}</h3>
                <p>{k.trainingFilename}</p>
                {k.decisionReason && <small>Reason: {k.decisionReason}</small>}
              </div>
            ))}
          </div>
          {!mine.data?.length && (
            <div className="detail-card">
              <h2>Submit application</h2>
              <form onSubmit={form.handleSubmit((v) => mutation.mutate(v))}>
                <div className="form-grid">
                  <label>Document category<input {...form.register('documentCategory')}/></label>
                  <label>Training filename<input {...form.register('trainingFilename')}/></label>
                  <label className="checkbox"><input type="checkbox" {...form.register('attested')}/> Training attestation</label>
                </div>
                <button className="primary" disabled={mutation.isPending}>Submit KYC</button>
              </form>
            </div>
          )}
        </>
      )}
    </>
  )
}

export function KycReviewPage() {
  const qc=useQueryClient()
  const [page,setPage]=useState(0)
  const queue=useQuery({queryKey:['kyc-queue',page],queryFn:async()=> (await kycApi.queue(page,20)).data})
  const decide=useMutation({mutationFn:({id,decision,reason})=>kycApi.decide(id,{decision,reason}),onSuccess:()=>{qc.invalidateQueries({queryKey:['kyc-queue']});toast.success('Decision recorded')},onError:(e)=>toast.error(e.response?.data?.message||'Unable to record decision')})
  return (
    <>
      <PageHeader title="KYC Review"/>
      {queue.isLoading ? <Loading/> : (
        <>
          <table>
            <thead><tr><th>Application</th><th>Submitted</th><th>Actions</th></tr></thead>
            <tbody>{queue.data?.content?.map((q) => (
              <tr key={q.applicationId}>
                <td>{q.applicationId}</td>
                <td>{new Date(q.submittedAt).toLocaleString()}</td>
                <td>
                  <button className="primary small" onClick={() => decide.mutate({id:q.applicationId,decision:'APPROVED',reason:'Approved after training review'})}>Approve</button>{' '}
                  <button className="danger small" onClick={() => { const reason=window.prompt('Rejection reason','Document details require correction'); if(reason) decide.mutate({id:q.applicationId,decision:'REJECTED',reason}) }}>Reject</button>
                </td>
              </tr>
            ))}</tbody>
          </table>
          <Pagination page={page} totalPages={queue.data?.totalPages||0} onChange={setPage}/>
        </>
      )}
    </>
  )
}

export function TransferPage() {
  const navigate=useNavigate()
  const queryClient=useQueryClient()
  const [step,setStep]=useState('form')
  const [payload,setPayload]=useState(null)
  const [result,setResult]=useState(null)
  const [idempotencyKey,setIdempotencyKey]=useState(null)
  const accounts=useQuery({queryKey:['accounts','transfer'],queryFn:async()=> (await accountApi.mine(0,100)).data})
  const beneficiaries=useQuery({queryKey:['beneficiaries','transfer'],queryFn:async()=> (await beneficiaryApi.list()).data})
  const schema=z.object({
    sourceAccountId:z.string().min(1,'Select a source account'),
    beneficiaryId:z.string().min(1,'Select a beneficiary'),
    amount:z.string().trim().min(1,'Enter an amount').regex(/^\d{1,15}(?:\.\d{1,4})?$/,'Use up to 15 integer digits and 4 decimal places').transform(Number).pipe(z.number().finite().min(0.0001,'Enter an amount of at least ₹0.0001').max(999999999999999,'Amount is too large')),
    currency:z.literal('INR'),
    remarks:z.string().trim().max(255,'Purpose must be 255 characters or fewer').optional(),
  })
  const form=useForm({resolver:zodResolver(schema),defaultValues:{currency:'INR'}})
  const mutation=useMutation({
    mutationFn:async({transfer,key})=>{
      const response=await transactionApi.transfer(transfer,key)
      if(!response.data?.transactionId)throw new Error('Transfer response was incomplete. Retry this transfer to safely check its status.')
      return response
    },
    onSuccess:(response)=>{
      setResult(response.data)
      setStep('result')
      queryClient.invalidateQueries({queryKey:['transactions']})
      queryClient.invalidateQueries({queryKey:['accounts']})
      toast.success('Transfer accepted')
    },
    onError:(error)=>toast.error(error.response?.data?.message||'Transfer could not be completed. Retry this transfer to safely check its status.'),
  })
  const sourceAccounts=(accounts.data?.content||[]).filter(account=>account.status==='ACTIVE'&&account.currency==='INR')
  const eligibleBeneficiaries=(beneficiaries.data||[]).filter(beneficiary=>beneficiary.eligibleForTransfer)
  const sourceAccount=sourceAccounts.find(account=>String(account.id)===payload?.sourceAccountId)
  const beneficiary=eligibleBeneficiaries.find(item=>item.beneficiaryId===payload?.beneficiaryId)
  const review=(values)=>{
    setPayload(values)
    setIdempotencyKey(crypto.randomUUID())
    setStep('confirm')
  }
  const startAnotherTransfer=()=>{
    form.reset({currency:'INR'})
    setPayload(null)
    setResult(null)
    setIdempotencyKey(null)
    mutation.reset()
    setStep('form')
  }
  const queriesLoading=accounts.isLoading||beneficiaries.isLoading
  const cannotSubmit=queriesLoading||accounts.isError||beneficiaries.isError||sourceAccounts.length===0||eligibleBeneficiaries.length===0
  return (
    <>
      <PageHeader title="Transfer Money" subtitle="Send money to an eligible beneficiary"/>
      {step==='form'&&(
        <>
          <ErrorAlert error={accounts.error} onRetry={()=>accounts.refetch()}/>
          <ErrorAlert error={beneficiaries.error} onRetry={()=>beneficiaries.refetch()}/>
          {queriesLoading?<Loading label="Loading accounts and beneficiaries..."/>:(
            <>
              {sourceAccounts.length===0&&<><EmptyState title="No eligible source account" text="An active INR account is required to make a transfer."/><button type="button" className="secondary" onClick={()=>navigate('/accounts')}>View accounts</button></>}
              {eligibleBeneficiaries.length===0&&<><EmptyState title="No eligible beneficiaries" text="Add and verify a beneficiary before making a transfer."/><button type="button" className="secondary" onClick={()=>navigate('/beneficiaries')}>Manage beneficiaries</button></>}
              <form className="detail-card" onSubmit={form.handleSubmit(review)} noValidate>
                <div className="form-grid">
                  <label>Source account
                    <select aria-invalid={Boolean(form.formState.errors.sourceAccountId)} {...form.register('sourceAccountId')}>
                      <option value="">Select account</option>
                      {sourceAccounts.map(account=><option key={account.id} value={account.id}>{account.accountType} •••• {String(account.accountNumber).slice(-4)}</option>)}
                    </select>
                    {form.formState.errors.sourceAccountId&&<small role="alert">{form.formState.errors.sourceAccountId.message}</small>}
                  </label>
                  <label>Beneficiary
                    <select aria-invalid={Boolean(form.formState.errors.beneficiaryId)} {...form.register('beneficiaryId')}>
                      <option value="">Select beneficiary</option>
                      {eligibleBeneficiaries.map(item=><option key={item.beneficiaryId} value={item.beneficiaryId}>{item.beneficiaryName} • {item.maskedAccountNumber}</option>)}
                    </select>
                    {form.formState.errors.beneficiaryId&&<small role="alert">{form.formState.errors.beneficiaryId.message}</small>}
                  </label>
                  <label>Amount (INR)
                    <input type="number" inputMode="decimal" min="0.0001" max="999999999999999" step="0.0001" aria-invalid={Boolean(form.formState.errors.amount)} {...form.register('amount')}/>
                    {form.formState.errors.amount&&<small role="alert">{form.formState.errors.amount.message}</small>}
                  </label>
                  <label>Currency<input {...form.register('currency')} readOnly/></label>
                  <label className="span-2">Purpose (optional)
                    <input maxLength={255} aria-invalid={Boolean(form.formState.errors.remarks)} {...form.register('remarks')}/>
                    {form.formState.errors.remarks&&<small role="alert">{form.formState.errors.remarks.message}</small>}
                  </label>
                </div>
                <button className="primary" disabled={cannotSubmit}><Send size={17}/>Review transfer</button>
              </form>
            </>
          )}
        </>
      )}
      {step==='confirm'&&payload&&(
        <div className="detail-card">
          <h2>Review and confirm</h2>
          <p>Check the details carefully before confirming. You can retry this request safely if the response is delayed.</p>
          <dl className="review-list">
            <dt>From</dt><dd>{sourceAccount?.accountType} •••• {String(sourceAccount?.accountNumber||'').slice(-4)}</dd>
            <dt>To</dt><dd>{beneficiary?.beneficiaryName} • {beneficiary?.maskedAccountNumber}<br/><small>{beneficiary?.bankName} · {beneficiary?.ifscCode}</small></dd>
            <dt>Amount</dt><dd>{Number(payload.amount).toLocaleString('en-IN',{style:'currency',currency:'INR',minimumFractionDigits:2,maximumFractionDigits:4})}</dd>
            <dt>Purpose</dt><dd>{payload.remarks||'—'}</dd>
          </dl>
          <ErrorAlert error={mutation.error}/>
          <div className="modal-actions">
            <button type="button" className="secondary" disabled={mutation.isPending||mutation.isError} onClick={()=>setStep('form')}>Back</button>
            <button type="button" className="primary" disabled={mutation.isPending} onClick={()=>mutation.mutate({transfer:payload,key:idempotencyKey})}>
              {mutation.isPending?'Submitting...':mutation.isError?'Retry transfer':'Confirm transfer'}
            </button>
          </div>
        </div>
      )}
      {step==='result'&&result&&(
        <div className="detail-card success-card">
          <ShieldCheck/>
          <h2>Transfer status: {result.status}</h2>
          <p>Reference: <strong>{result.reference||'Pending'}</strong></p>
          <p>{Number(result.amount??payload.amount).toLocaleString('en-IN',{style:'currency',currency:result.currency||'INR',minimumFractionDigits:2,maximumFractionDigits:4})}</p>
          <button type="button" className="primary" onClick={()=>navigate('/transactions')}>View transactions</button>{' '}
          <button type="button" className="secondary" onClick={startAnotherTransfer}>Make another transfer</button>
        </div>
      )}
    </>
  )
}

export function TransactionsPage() {
  const [filter,setFilter]=useState('')
  const query=useQuery({queryKey:['transactions'],queryFn:async()=> (await transactionApi.list()).data})
  const rows=(Array.isArray(query.data)?query.data:query.data?.content||[]).filter(t=>!filter||`${t.reference} ${t.status}`.toLowerCase().includes(filter.toLowerCase()))
  return <><PageHeader title="Transactions" subtitle="Search and review your transaction history"/><div className="toolbar"><input placeholder="Search reference or status" value={filter} onChange={e=>setFilter(e.target.value)}/></div><ErrorAlert error={query.error}/>{query.isLoading?<Loading/>:rows.length?<div className="data-table"><table><thead><tr><th>Date</th><th>Reference</th><th>Amount</th><th>Currency</th><th>Status</th></tr></thead><tbody>{rows.map(t=><tr key={t.transactionId}><td>{t.createdAt?new Date(t.createdAt).toLocaleString(): '—'}</td><td><a href={`/transactions/${t.transactionId}`}>{t.reference}</a></td><td>{t.amount}</td><td>{t.currency}</td><td><span className="status">{t.status}</span></td></tr>)}</tbody></table></div>:<EmptyState title="No transactions" text="Your completed and pending transfers will appear here."/>}</>
}

export function TransactionDetailsPage() {
  const {id}=useParams()
  const query=useQuery({queryKey:['transaction',id],queryFn:async()=> (await transactionApi.get(id)).data})
  if(query.isLoading)return <Loading/>
  return <><PageHeader title="Transaction Details"/><ErrorAlert error={query.error}/><div className="detail-card"><dl className="review-list"><dt>Reference</dt><dd>{query.data?.reference}</dd><dt>Status</dt><dd>{query.data?.status}</dd><dt>Source account</dt><dd>{query.data?.sourceAccountId}</dd><dt>Destination account</dt><dd>{query.data?.destinationAccountId||'—'}</dd><dt>Amount</dt><dd>{query.data?.amount} {query.data?.currency}</dd></dl></div></>
}

export function NotificationsPage() {
  const qc=useQueryClient()
  const [page,setPage]=useState(0)
  const query=useQuery({queryKey:['notifications',page],queryFn:async()=> (await notificationApi.list(page,10)).data})
  const mark=useMutation({mutationFn:notificationApi.markRead,onSuccess:()=>qc.invalidateQueries({queryKey:['notifications']})})
  return <><PageHeader title="Notifications"/><ErrorAlert error={query.error}/>{query.isLoading?<Loading/>:query.data?.content?.length?<><div className="notification-list">{query.data.content.map(n=><article className={n.read?'':'unread'} key={n.notificationId}><div><h3>{n.title}</h3><p>{n.message}</p><small>{n.createdAt?new Date(n.createdAt).toLocaleString():''}</small></div>{!n.read&&<button className="secondary" onClick={()=>mark.mutate(n.notificationId)}>Mark read</button>}</article>)}</div><Pagination page={page} totalPages={query.data.totalPages} onChange={setPage}/></>:<EmptyState title="No notifications" text="Banking alerts will appear here."/>}</>
}

const createProfileSchema = z.object({
  firstName: z.string().trim().min(1, 'Required'),
  middleName: z.string().optional(),
  lastName: z.string().trim().min(1, 'Required'),
  dateOfBirth: z.string().min(1, 'Required').refine((v) => new Date(v) < new Date(), 'Must be in the past'),
  email: z.string().email(),
  mobileNumber: z.string().trim().min(1, 'Required'),
  line1: z.string().trim().min(1, 'Required'),
  line2: z.string().optional(),
  city: z.string().trim().min(1, 'Required'),
  state: z.string().trim().min(1, 'Required'),
  postalCode: z.string().regex(/^[0-9]{6}$/, 'Enter a 6-digit postal code'),
  country: z.string().trim().min(1, 'Required'),
})

function CreateProfileForm() {
  const { user } = useAuth()
  const qc = useQueryClient()
  const form = useForm({ resolver: zodResolver(createProfileSchema), defaultValues: { email: user?.email || '', country: 'India' } })
  const mutation = useMutation({
    mutationFn: ({ line1, line2, city, state, postalCode, country, ...profile }) =>
      customerApi.create({ ...profile, addresses: [{ type: 'HOME', line1, line2, city, state, postalCode, country, primaryAddress: true }] }),
    onSuccess: (r) => { qc.setQueryData(['customer-profile'], r.data); toast.success('Profile created') },
    onError: (e) => toast.error(e.response?.data?.message || 'Unable to create profile'),
  })
  const field = (name, label, props) => <label>{label}<input {...props} {...form.register(name)} />{form.formState.errors[name] && <small>{form.formState.errors[name].message}</small>}</label>
  return <form className="detail-card" onSubmit={form.handleSubmit((v) => mutation.mutate(v))}>
    <div className="form-grid">
      {field('firstName', 'First name')}
      {field('middleName', 'Middle name (optional)')}
      {field('lastName', 'Last name')}
      {field('dateOfBirth', 'Date of birth', { type: 'date' })}
      {field('email', 'Email', { type: 'email', readOnly: Boolean(user?.email) })}
      {field('mobileNumber', 'Mobile number', { type: 'tel' })}
      {field('line1', 'Address line 1')}
      {field('line2', 'Address line 2 (optional)')}
      {field('city', 'City')}
      {field('state', 'State')}
      {field('postalCode', 'Postal code', { inputMode: 'numeric' })}
      {field('country', 'Country')}
    </div>
    <button className="primary" disabled={mutation.isPending}>Create profile</button>
  </form>
}

export function ProfilePage() {
  const query=useCustomerProfile()
  const qc=useQueryClient()
  const schema=z.object({firstName:z.string().min(1),middleName:z.string().optional(),lastName:z.string().min(1),alternatePhone:z.string().optional(),occupation:z.string().optional(),employmentStatus:z.string().optional(),annualIncomeBand:z.string().optional()})
  const form=useForm({resolver:zodResolver(schema)})
  const mutation=useMutation({mutationFn:customerApi.update,onSuccess:(r)=>{qc.setQueryData(['customer-profile'],r.data);toast.success('Profile updated')},onError:(e)=>toast.error(e.response?.data?.message||'Unable to update profile')})
  if(query.isLoading)return <Loading/>
  if(query.error?.response?.status===404)return <><PageHeader title="Create your profile"/><CreateProfileForm/></>
  return <><PageHeader title="My Profile"/><ErrorAlert error={query.error}/><form className="detail-card" onSubmit={form.handleSubmit(v=>mutation.mutate(v))}><div className="form-grid"><label>First name<input defaultValue={query.data?.firstName||''} {...form.register('firstName')}/></label><label>Middle name<input defaultValue={query.data?.middleName||''} {...form.register('middleName')}/></label><label>Last name<input defaultValue={query.data?.lastName||''} {...form.register('lastName')}/></label><label>Alternate phone<input defaultValue={query.data?.alternatePhone||''} {...form.register('alternatePhone')}/></label><label>Occupation<input defaultValue={query.data?.occupation||''} {...form.register('occupation')}/></label><label>Employment status<input defaultValue={query.data?.employmentStatus||''} {...form.register('employmentStatus')}/></label><label>Annual income band<input defaultValue={query.data?.annualIncomeBand||''} {...form.register('annualIncomeBand')}/></label></div><button className="primary" disabled={mutation.isPending}>Save changes</button></form></>
}

export function SecurityPage() {
  const {logout}=useAuth()
  const navigate=useNavigate()
  const sessions=useQuery({queryKey:['sessions'],queryFn:async()=> (await authApi.sessions()).data})
  const leave=async()=>{await logout();navigate('/login')}
  return <><PageHeader title="Security"/><div className="detail-card"><h2>Active sessions</h2>{sessions.isLoading?<Loading/>:<ul>{sessions.data?.map((s,i)=><li key={i}>{s}</li>)}</ul>}<button className="danger" onClick={leave}>Logout all sessions</button></div></>
}

export default function App() {
  return <Routes>
    <Route path="/login" element={<LoginPage/>}/>
    <Route path="/register" element={<RegisterPage/>}/>
    <Route element={<ProtectedRoute><AppLayout/></ProtectedRoute>}>
      <Route path="/" element={<Navigate to="/dashboard" replace/>}/>
      <Route path="/dashboard" element={<DashboardPage/>}/>
      <Route path="/accounts" element={<AccountsPage/>}/>
      <Route path="/accounts/:id" element={<AccountDetailsPage/>}/>
      <Route path="/beneficiaries" element={<BeneficiariesPage/>}/>
      <Route path="/kyc" element={<KycPage/>}/>
      <Route path="/kyc/review" element={<RoleRoute roles={['KYC_REVIEWER','ROLE_KYC_REVIEWER','ADMIN','ROLE_ADMIN']}><KycReviewPage/></RoleRoute>}/>
      <Route path="/transfer" element={<TransferPage/>}/>
      <Route path="/transactions" element={<TransactionsPage/>}/>
      <Route path="/transactions/:id" element={<TransactionDetailsPage/>}/>
      <Route path="/notifications" element={<NotificationsPage/>}/>
      <Route path="/profile" element={<ProfilePage/>}/>
      <Route path="/security" element={<SecurityPage/>}/>
    </Route>
    <Route path="*" element={<Navigate to="/dashboard" replace/>}/>
  </Routes>
}
