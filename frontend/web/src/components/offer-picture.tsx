import { CategoryArt } from "@/components/category-art";
import { Photo } from "@/components/photo";
import type { Offer } from "@/lib/api/types";

type OfferPictureProps = { offer: Pick<Offer, "imageId" | "category" | "title">; sizes: string; className?: string };

export function OfferPicture({ offer, sizes, className }: OfferPictureProps) {
  return offer.imageId ? (
    <Photo id={offer.imageId} alt={offer.title} sizes={sizes} className={className} />
  ) : (
    <CategoryArt category={offer.category} className={className} />
  );
}
