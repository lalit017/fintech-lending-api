/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        base: "#0B1220",
        surface: "#131B2C",
        surface2: "#1B2540",
        border: "#26314A",
        ink: "#EDEFF5",
        muted: "#8793AD",
        gold: {
          DEFAULT: "#D4A24C",
          soft: "#E6C381",
        },
        approved: "#34B896",
        rejected: "#E5484D",
        review: "#F2A93B",
      },
      fontFamily: {
        display: ["Fraunces", "serif"],
        body: ["Inter", "system-ui", "sans-serif"],
        mono: ["IBM Plex Mono", "monospace"],
      },
    },
  },
  plugins: [],
};
