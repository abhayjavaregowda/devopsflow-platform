export default function PageHeader({ eyebrow, title, description, children }) {
  return <div className="mb-7 flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
    <div>{eyebrow && <p className="mb-1 text-xs font-bold uppercase tracking-[.18em] text-brand-600">{eyebrow}</p>}<h1 className="text-2xl font-bold tracking-tight text-ink sm:text-3xl">{title}</h1>{description && <p className="mt-2 max-w-2xl text-sm text-slate-500">{description}</p>}</div>
    {children && <div className="flex shrink-0 gap-3">{children}</div>}
  </div>
}
