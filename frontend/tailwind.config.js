/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: '#101828',
        brand: { 50: '#eef4ff', 500: '#6172f3', 600: '#444ce7', 700: '#3538cd' },
      },
      boxShadow: { panel: '0 1px 2px rgba(16,24,40,.04), 0 8px 24px rgba(16,24,40,.05)' },
    },
  },
  plugins: [],
}
