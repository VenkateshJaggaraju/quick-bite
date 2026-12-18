import biryaniImage from '../../assets/biryani-combo.avif'
import barbequeImage from '../../assets/bourbique.jpeg'
import muttonImage from '../../assets/mutton-bone.avif'

const FEATURED_DISHES = [
  { name: 'Biryani Combo', image: biryaniImage, detail: 'Aromatic biryani with all the extras' },
  { name: 'Barbeque', image: barbequeImage, detail: 'Smoky, flame grilled favorites' },
  { name: 'Mutton Bone', image: muttonImage, detail: 'Slow cooked mutton comfort food' },
]

export default function Home() {
  return (
    <section className="min-h-[calc(100vh-100px)]">
      <div className="mb-4">
        <p className="text-sm font-semibold uppercase tracking-wider text-orange-500">QuickChaat picks</p>
        <h1 className="mt-1 text-2xl font-bold text-white">Good food, delivered</h1>
      </div>
      <div className="grid gap-4 sm:grid-cols-3">
        {FEATURED_DISHES.map((dish) => (
          <article key={dish.name} className="overflow-hidden rounded-xl border border-stone-700 bg-[#111111] shadow-sm">
            <img src={dish.image} alt={dish.name} className="h-44 w-full object-cover sm:h-44" />
            <div className="p-4">
              <h2 className="font-semibold text-stone-100">{dish.name}</h2>
              <p className="mt-1 text-sm text-stone-400">{dish.detail}</p>
            </div>
          </article>
        ))}
      </div>
    </section>
  )
}
