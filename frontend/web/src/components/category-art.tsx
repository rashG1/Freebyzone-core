import type { ReactNode } from "react";
import type { Category } from "@/lib/api/types";

const pictures: Record<Category, { label: string; drawing: ReactNode }> = {
  DRINKS: {
    label: "A cup of hot coffee",
    drawing: (
      <>
        <rect width="358" height="190" fill="#FFD23F" />
        <circle cx="250" cy="70" r="118" fill="#FFE27F" />
        <rect y="150" width="358" height="40" fill="#8E1040" />
        <path d="M78 158h200l-14 14a20 20 0 0 1-14 5H106a20 20 0 0 1-14-5z" fill="#FFF" />
        <path d="M178 177h72a20 20 0 0 0 14-5l14-14H178z" fill="#E7D9DF" />
        <path d="M236 84h20a26 26 0 0 1 0 52h-26" fill="none" stroke="#E7D9DF" strokeWidth="12" />
        <path d="M112 70h132v40a48 48 0 0 1-48 48h-36a48 48 0 0 1-48-48z" fill="#FFF" />
        <path d="M206 70h38v40a48 48 0 0 1-48 48h-20c22-14 30-46 30-88z" fill="#E7D9DF" />
        <ellipse cx="178" cy="70" rx="66" ry="14" fill="#FFF" />
        <ellipse cx="178" cy="71" rx="57" ry="10" fill="#6A3520" />
        <path d="M156 46c-10-12 8-18 0-32M184 44c-10-12 8-20 0-34M210 48c-9-10 7-16 0-28" fill="none" stroke="#FFF" strokeWidth="6" strokeLinecap="round" />
      </>
    ),
  },
  FOOD: {
    label: "A plate of kottu",
    drawing: (
      <>
        <rect width="358" height="190" fill="#F0743E" />
        <circle cx="179" cy="100" r="84" fill="#FFF" />
        <circle cx="179" cy="100" r="66" fill="#F4E4EA" />
        <path d="M128 108c7-40 33-55 55-51s44 18 48 48c-18 26-84 29-103 3z" fill="#D9902F" />
        <path d="M139 100l29-18M168 111l33-26M186 75l30 22M153 78l19 26M197 111l22-14" stroke="#FFD98A" strokeWidth="9" strokeLinecap="round" />
        <path d="M157 67l15 8M205 86l11-8M179 97l11 11" stroke="#2F7A3D" strokeWidth="7" strokeLinecap="round" />
      </>
    ),
  },
  PHONES: {
    label: "New phones",
    drawing: (
      <>
        <rect width="358" height="190" fill="#1D5FBF" />
        <circle cx="179" cy="110" r="130" fill="#3E7DD8" />
        <g transform="rotate(-14 104 130)">
          <rect x="66" y="50" width="78" height="170" rx="13" fill="#101A33" />
          <rect x="73" y="58" width="64" height="154" rx="7" fill="#FFB3CD" />
        </g>
        <g transform="rotate(14 254 130)">
          <rect x="214" y="50" width="78" height="170" rx="13" fill="#101A33" />
          <rect x="221" y="58" width="64" height="154" rx="7" fill="#BDEBE6" />
        </g>
        <rect x="134" y="20" width="90" height="190" rx="15" fill="#101A33" />
        <rect x="142" y="29" width="74" height="172" rx="8" fill="#BFE0FF" />
        <circle cx="194" cy="58" r="10" fill="#FFF" />
        <path d="M142 132l26-32 22 22 26-28v96h-74z" fill="#FFD23F" />
      </>
    ),
  },
  BEAUTY: {
    label: "A pair of scissors",
    drawing: (
      <>
        <rect width="358" height="190" fill="#2B9C94" />
        <circle cx="185" cy="90" r="82" fill="#4DB9B0" />
        <path d="M145 18l64 118M213 18l-64 118" stroke="#FFF" strokeWidth="14" strokeLinecap="round" />
        <circle cx="140" cy="152" r="20" fill="none" stroke="#231018" strokeWidth="12" />
        <circle cx="218" cy="152" r="20" fill="none" stroke="#231018" strokeWidth="12" />
        <circle cx="179" cy="80" r="6" fill="#231018" />
      </>
    ),
  },
  FASHION: {
    label: "A shirt on a hanger",
    drawing: (
      <>
        <rect width="358" height="190" fill="#F6C6D6" />
        <circle cx="118" cy="104" r="104" fill="#FBDDE7" />
        <path d="M179 40c0-15 19-13 17-27-2-12-21-11-22 1" fill="none" stroke="#231018" strokeWidth="6" strokeLinecap="round" />
        <path d="M179 40l66 30H113z" fill="none" stroke="#231018" strokeWidth="6" strokeLinejoin="round" />
        <path d="M145 58c9 19 59 19 68 0l50 24 22 50-34 15-11-18v78H118v-78l-11 18-34-15 22-50z" fill="#C2185B" />
        <path d="M213 58l50 24 22 50-34 15-11-18v78h-34c12-44 14-96 7-149z" fill="#8E1040" />
        <path d="M145 58c9 19 59 19 68 0" fill="none" stroke="#FFD23F" strokeWidth="7" />
        <circle cx="179" cy="126" r="19" fill="#FFD23F" />
      </>
    ),
  },
  OTHER: {
    label: "A wrapped gift",
    drawing: (
      <>
        <rect width="358" height="190" fill="#8E1040" />
        <circle cx="245" cy="74" r="112" fill="#A8245A" />
        <rect x="103" y="92" width="152" height="106" fill="#FFD23F" />
        <rect x="205" y="92" width="50" height="106" fill="#E5B51F" />
        <rect x="91" y="70" width="176" height="32" rx="5" fill="#FFE27F" />
        <rect x="163" y="70" width="32" height="128" fill="#FFF" />
        <path d="M179 70c-13-38-62-46-62-20 0 20 36 21 62 20zM179 70c13-38 62-46 62-20 0 20-36 21-62 20z" fill="none" stroke="#FFF" strokeWidth="12" strokeLinejoin="round" />
      </>
    ),
  },
};

export function CategoryArt({ category, className }: { category: Category; className?: string }) {
  const { label, drawing } = pictures[category];
  return (
    <svg viewBox="0 0 358 190" preserveAspectRatio="xMidYMid slice" role="img" aria-label={label} className={className}>
      {drawing}
    </svg>
  );
}
