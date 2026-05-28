/*
 * CityDB v4 Solar - Solar Potential Analysis for CityGML Semantic 3D City Models
 * Copyright (C) 2015-2026 Chair of Geoinformatics, Technical University of Munich (TUM)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Authors:
 *   - Bruno Willenborg
 *   - Maximilian Sindram
 *   - Thomas H. Kolbe (thomas.kolbe@tum.de)
 *
 * The implementation is based on concepts and findings developed
 * at the Chair of Geoinformatics, Technical University of Munich (TUM),
 * all of which have been published in articles and technical reports.
 */
package texture.worker;

import org.citydb.api.concurrent.PoolSizeAdaptationStrategy;
import org.citydb.api.concurrent.WorkerFactory;
import org.citydb.api.concurrent.WorkerPool;
import texture.Texture;

/**
 * TextureWorkerPool.
 */
public class TextureWorkerPool extends WorkerPool<Texture> {

    public TextureWorkerPool(int corePoolSize, int maximumPoolSize,
                             WorkerFactory<Texture> workerFactory, int queueSize) {
        super("Texture Pool", corePoolSize, maximumPoolSize,
          PoolSizeAdaptationStrategy.AGGRESSIVE, workerFactory, queueSize);
    }

}
