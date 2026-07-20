const sportsBackgroundItems = [
  { className: "sports-background__ball--tennis", symbol: "🎾" },
  { className: "sports-background__ball--football", symbol: "⚽" },
  { className: "sports-background__ball--basketball", symbol: "🏀" },
  { className: "sports-background__ball--volleyball", symbol: "🏐" },
  { className: "sports-background__ball--rugby", symbol: "🏉" },
  { className: "sports-background__ball--baseball", symbol: "⚾" },
];

function SportsBackground() {
  return (
    <div className="sports-background" aria-hidden="true">
      {sportsBackgroundItems.map((item) => (
        <span
          className={`sports-background__ball ${item.className}`}
          key={item.className}
        >
          {item.symbol}
        </span>
      ))}
    </div>
  );
}

export default SportsBackground;
