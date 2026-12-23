import { dayLabel } from "@/lib/dates";

export const shop = { id: "lake-road-cafe", name: "Lake Road Café" };

export const visits = [
  { time: "8 to 10", count: 14 },
  { time: "10 to 12", count: 9 },
  { time: "12 to 2", count: 17 },
  { time: "2 to 5", count: 4 },
  { time: "5 to 7", count: 15 },
  { time: "7 to 9", count: 11 },
];

export const getShopOffers = () => [
  { name: "10% off breakfast", status: "Live", when: "Weekdays, 7 to 10 AM", claimed: "84", used: "61" },
  { name: "Buy one cake, get one", status: "Scheduled", when: `Opens ${dayLabel(3)}, 9 AM`, claimed: "0 of 30", used: "0" },
  { name: "Free iced tea", status: "Ended", when: dayLabel(-7), claimed: "20 of 20", used: "17" },
];
