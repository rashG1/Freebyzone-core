import { getImageProps } from "next/image";

type PhotoProps = { id: string; alt: string; sizes: string; className?: string };

export function Photo({ id, alt, sizes, className = "" }: PhotoProps) {
  const { props } = getImageProps({ src: `/api/images/${id}`, alt, width: 1600, height: 900, sizes });
  return (
    <picture className="contents">
      <img {...props} alt={alt} style={undefined} className={`object-cover ${className}`} />
    </picture>
  );
}
