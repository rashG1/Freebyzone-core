type SearchFormProps = { action: string; label: string; placeholder: string; value: string };

export function SearchForm({ action, label, placeholder, value }: SearchFormProps) {
  return (
    <form action={action} role="search" className="flex max-w-xl flex-col gap-1.5">
      <label htmlFor="q" className="font-semibold">
        {label}
      </label>
      <div className="flex gap-2">
        <input
          id="q"
          name="q"
          type="search"
          maxLength={80}
          defaultValue={value}
          placeholder={placeholder}
          className="h-12 min-w-0 flex-1 rounded-md border-2 border-royal-field bg-white px-3.5"
        />
        <button type="submit" className="btn bg-royal text-white">
          Search
        </button>
      </div>
    </form>
  );
}
