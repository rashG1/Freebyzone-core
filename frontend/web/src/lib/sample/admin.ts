import type { ReviewList } from "@/components/dashboard/review-board";
import { dayLabel } from "@/lib/dates";

const ok = (text: string) => ({ text, ok: true });
const missing = (text: string) => ({ text, ok: false });

export const getApplications = (): ReviewList => [
  {
    id: "green-leaf",
    name: "Green Leaf Bakers",
    columns: ["Bakery", "Today"],
    points: [ok("Owner phone number verified"), ok("Business registration uploaded"), ok("Address matches the registration"), ok("Shop photo uploaded")],
  },
  {
    id: "pedal-point",
    name: "Pedal Point Cycles",
    columns: ["Bicycle shop", "Yesterday"],
    points: [ok("Owner phone number verified"), ok("Business registration uploaded"), ok("Address matches the registration"), missing("No shop photo yet")],
  },
  {
    id: "star-gift",
    name: "Star Gift Centre",
    columns: ["Gift shop", dayLabel(-2)],
    points: [ok("Owner phone number verified"), missing("Registration name is different from the shop name"), missing("Address could not be matched"), ok("Shop photo uploaded")],
  },
];

export const getAccounts = (): ReviewList => [
  {
    id: "device",
    name: "+94 •• ••• 0148",
    columns: ["Customer", "9 accounts on one device"],
    story: "Nine verified phone numbers used the same device and entered the same draw.",
    points: [{ text: "All 9 joined on the same day" }, { text: "All 9 entered the Nova Mobile draw" }, { text: "No visits to any shop yet" }],
  },
  {
    id: "quick-bite",
    name: "Quick Bite Corner",
    columns: ["Shop", "Refused 4 valid claims"],
    story: "Four customers say the shop refused a valid QR code this week.",
    points: [{ text: "4 reports from 4 different customers" }, { text: "31 claims used normally this month" }, { text: "No earlier warnings" }],
  },
  {
    id: "two-cities",
    name: "+94 •• ••• 0171",
    columns: ["Customer", "Claims in two cities, 6 minutes apart"],
    story: "Two claims were made far apart in a short time. This can also happen on mobile internet.",
    points: [{ text: "One claim in Kandy, one in Galle" }, { text: "Member since October" }, { text: "12 claims used normally" }],
  },
];

export const weekNumbers = [
  { value: "38", label: "approved shops" },
  { value: "61", label: "live offers" },
  { value: "1,420", label: "claims" },
  { value: "1,065", label: "used in shops, 75% of claims" },
];
