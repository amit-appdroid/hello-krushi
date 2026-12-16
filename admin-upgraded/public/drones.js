document.getElementById('NoProduct').classList.remove('d-none');
document.getElementById('renderDroneBookings').classList.add('d-none');
document.getElementById('dronescollection').classList.add('d-none');
document.getElementById('NextBt').disabled = true;

var pagestatus = 0;
var paginationIndex = 0;
var tempcoll = [];
var orginalcollection = [];
var serialNumber = 0;
var lastVisible;
var DroneQuery = firebase.firestore().collection('DroneBookings').orderBy('date', 'desc');

function renderDroneBookings() {
    pagestatus = 0;
    paginationIndex = 0;
    tempcoll = [];
    orginalcollection = [];
    serialNumber = 0;
    DroneQuery = firebase.firestore().collection('DroneBookings').orderBy('date', 'desc');

    DroneQuery.limit(10).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        querySnapshot.forEach((doc) => {
            tempcoll.push({
                id: doc.id,
                serialNumber: ++serialNumber,
                ...doc.data()
            });
        })
    }).then(() => {
        if (tempcoll.length > 0) {
            orginalcollection[pagestatus] = tempcoll;
            console.log(orginalcollection);
            $("#renderDroneBookings").html('');
            renderDroneProducts(orginalcollection, pagestatus);
            document.getElementById('dronescollection').classList.remove('d-none');
            document.getElementById('NextBt').disabled = false;
            document.getElementById('NoProduct').classList.add('d-none');
            document.getElementById('renderDroneBookings').classList.remove('d-none');
        } else {
            document.getElementById('NextBt').disabled = true;
            document.getElementById('NoProduct').classList.remove('d-none');
            document.getElementById('renderDroneBookings').classList.add('d-none');
            document.getElementById('dronescollection').classList.add('d-none');
        }
    })
}

renderDroneBookings();

function renderDroneProducts(orginalcollection, pagestatus) {
    orginalcollection[pagestatus].forEach((data) => {
        $("#renderDroneBookings").append(`
            <tr id="${data?.id}-drone">
                <td>${data?.serialNumber}</td>
                <td>${data?.userName || ''}</td>
                <td>${data?.crop || ''}</td>
                <td>${data?.address?.mobile || ''}</td>
                <td>${data?.area || ''}</td>
                <td>${data?.pricing}.00</td>
                <td>${data?.address?.district || ''}</td>
                <td>
                    <button type="button" class="btn btn-sm btn-danger border-0 shadow-sm rounded-0" onclick="clickToDeleteDrone('${data.id}')">
                        <i class="fas fa-trash fa-sm"></i>
                    </button>
                </td>
            </tr> 
        `);
    })
}

// function nextPage() {
//     DroneQuery.startAfter(lastVisible).limit(10)
//         .get().then((querySnapshot) => {
//             if (querySnapshot.size === 0) {
//                 document.getElementById('NextBt').disabled = true;
//                 swal("There is no data is available");
//                 return;
//             }
//             else {
//                 paginationIndex++;
//                 pagestatus++;
//                 $("#renderDroneBookings").html('');
//                 lastVisible = querySnapshot.docs[querySnapshot.size - 1];
//                 querySnapshot.forEach((doc) => {
//                     tempcoll.push({
//                         id: doc.id,
//                         serialNumber: ++serialNumber,
//                         ...doc.data()
//                     });
//                 })
//                 orginalcollection[pagestatus] = tempcoll;
//                 console.log(orginalcollection, pagestatus);
//                 renderDroneProducts(orginalcollection, pagestatus)
//             }
//         });
// }

var PrevBt = document.getElementById('PrevBt');
var NextBt = document.getElementById('NextBt');

function nextPage() {
    tempcoll = [];
    if (pagestatus === paginationIndex) {
        paginationIndex++;
        pagestatus++;
        DroneQuery.startAfter(lastVisible).limit(10)
            .get().then((querySnapshot) => {
                if (querySnapshot.size === 0) {
                    NextBt.disabled = true;
                    swal("There is no data is available");
                    return;
                }
                else {
                    $("#renderDroneBookings").html('');
                    lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                    querySnapshot.forEach((doc) => {
                        tempcoll.push({
                            id: doc.id,
                            serialNumber: ++serialNumber,
                            ...doc.data()
                        });
                    })
                    orginalcollection[pagestatus] = tempcoll;
                    console.log(orginalcollection);
                    renderDroneProducts(orginalcollection, pagestatus);
                }
            });
    }
    else {
        if (orginalcollection.length - 1 !== pagestatus) {
            $("#renderDroneBookings").html('');
            renderDroneProducts(orginalcollection, pagestatus + 1);
            pagestatus++;
            NextBt.disabled = false;
        }
        else {
            NextBt.disabled = true;
            swal("There is no data is available")
        }
        console.log(orginalcollection)
        console.log(`pagestatus : ${pagestatus} , paginationIndex : ${paginationIndex}`)
    }
    PrevBt.disabled = false;

}


function previousPage() {
    NextBt.disabled = false;
    if (pagestatus > 0) {
        $("#renderDroneBookings").html('');
        pagestatus--;
        renderDroneProducts(orginalcollection, pagestatus)
        if (orginalcollection.length === 1 && pagestatus === 0) {
            NextBt.disabled = true;
        } else {
            NextBt.disabled = false;
        }
    }
    if (pagestatus === 0) {
        PrevBt.disabled = true;
    }
}


function uploadDroneImages(value, preview) {
    if (value === 'adduploadDroneImage') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("adduploadDroneImage");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(preview).src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`Drones/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        console.log(url);
                        document.getElementById(preview).src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            swal("Please upload a Logo file");
        }
    } else if (value === 'updateuploadDroneImage') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("updateuploadDroneImage");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(preview).src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`Drones/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        console.log(url);
                        document.getElementById(preview).src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image file");
            }
        } else {
            swal("Please upload a file");
        }
    }
}


function clickToDeleteDrone(id) {
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this document",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("DroneBookings").doc(id).delete()
            .then(function () {
                let subsWrapper = document.getElementById(`${id}-drone`)
                subsWrapper.remove();
                swal("Successfull", "Document Deleted ", "success")
            }).catch(function (e) {
                console.error("Error removing document: ", e)
            })
    })
}


function clickToCreateTheDroneBookings(btnid) {
    var ImagePreview = document.getElementById('addedDroneImagePreview');
    var Title = document.getElementById('adddroneTitle');
    var Description = document.getElementById('adddroneDescription');
    var Price = document.getElementById('adddronePrice');
    var SellingPrice = document.getElementById('adddronesellingPrice');

    if (
        ImagePreview.src !== ('' || 'https://static.thenounproject.com/png/1231030-200.png') &&
        Title.value !== '' &&
        Description.value !== '' &&
        Price.value !== '' &&
        SellingPrice.value !== ''
    ) {
        $(`#${btnid}`).html('<i class="fas fa-spinner fa-spin fa-sm mx-1"></i> Creating..');

        firebase.firestore().collection('DroneBookings').add({
            title: Title.value,
            description: Description.value,
            price: Price.value,
            sellingPrice: SellingPrice.value,
            img: ImagePreview.src,
            date: firebase.firestore.Timestamp.fromDate(new Date())
        }).then(() => {
            $(`#${btnid}`).html('Created..');
            swal("Successfully..!", "Successfully data uplaoded.....:-)", "success").then(() => {
                $(`#${btnid}`).html('Create');
                renderDroneBookings();
                $("#adddrone").modal('hide');
                Title.value = '';
                Description.value = '';
                Price.value = '';
                SellingPrice.value = '';
                ImagePreview.src = 'https://static.thenounproject.com/png/1231030-200.png';
            });
        })
    } else {
        if (Description.value === '') {
            swal("Please fill up the description");
        }
        if (SellingPrice.value === '') {
            swal("Please fill up selling price");
        }
        if (Price.value === '') {
            swal("Please fill up price");
        }
        if (Title.value === '') {
            swal("Please fill up the title");
        }
        if (ImagePreview.src === ('' || 'https://static.thenounproject.com/png/1231030-200.png')) {
            swal("Please upload image");
        }
    }

}


function clickToEditDrone(documentid) {
    console.log(documentid);
    $("#updatedrone").modal('show');

    var ImagePreview = document.getElementById('updateedDroneImagePreview');
    var Title = document.getElementById('updatedroneTitle');
    var Description = document.getElementById('updatedroneDescription');
    var Price = document.getElementById('updatedronePrice');
    var SellingPrice = document.getElementById('updatedronesellingPrice');

    firebase.firestore().collection('DroneBookings').doc(documentid).get().then((doc) => {
        if (doc.exists) {
            ImagePreview.src = doc.data().img || 'https://static.thenounproject.com/png/1231030-200.png';
            Title.value = doc.data().title;
            Description.value = doc.data().description;
            Price.value = doc.data().price;
            SellingPrice.value = doc.data().sellingPrice;
        }
    });

    $("#clickToUpdateTheDroneBookings").on('click', function () {

        if (
            ImagePreview.src !== ('' || 'https://static.thenounproject.com/png/1231030-200.png') &&
            Title.value !== '' &&
            Description.value !== '' &&
            Price.value !== '' &&
            SellingPrice.value !== ''
        ) {
            $(this).html('<i class="fas fa-spinner fa-spin fa-sm mx-1"></i> Updating..');

            firebase.firestore().collection('DroneBookings').doc(documentid).update({
                title: Title.value,
                description: Description.value,
                price: Price.value,
                sellingPrice: SellingPrice.value,
                img: ImagePreview.src
            }).then(() => {
                $(this).html('Updated..');
                swal("Successfully..:-)", "Successfully data uplaoded...", "success").then(() => {
                    $(this).html('Update');
                    $("#updatedrone").modal('hide');
                    $(`#${documentid}-drone`).append(` 
                            <div class="card border-success shadow-none rounded-0">
                                <div class="card-body">
                                    <img src="${ImagePreview.src}" style="width:100%; height:100px; object-fit:cover;" class="rounded card-img mb-2" alt="${Title.value}" />
                                    <div class="text-center" >
                                        <h4 class="text-drone-title" >${Title.value}</h5>
                                        <div class="desc-drone" >${Description.value}</div>
                                    </div>
                                </div>
                                <div class="card-footer bg-transparent border-0 rounded-0">
                                    <button type="button" class="btn btn-success border-0 shadow-sm rounded-0" onclick="clickToEditDrone('${documentid}')">
                                        <i class="fas fa-eye fa-sm"></i>
                                    </button>
                                    <button type="button" class="btn btn-warning border-0 shadow-sm rounded-0" onclick="clickToDeleteDrone('${documentid}')">
                                        <i class="fas fa-trash fa-sm"></i>
                                    </button>
                                </div>
                            </div> 
                    `);
                });
            })
        } else {
            if (Description.value === '') {
                swal("Please fill up the description");
            }
            if (SellingPrice.value === '') {
                swal("Please fill up selling price");
            }
            if (Price.value === '') {
                swal("Please fill up price");
            }
            if (Title.value === '') {
                swal("Please fill up the title");
            }
            if (ImagePreview.src === ('' || 'https://static.thenounproject.com/png/1231030-200.png')) {
                swal("Please upload image");
            }
        }
    })


}


var FilterDrones = {
    mobile: "",
    district: "",
    taluka: "",
    village: ""
}



document.getElementById("resetFilters").addEventListener("click", ResetFilterSearch);
function ResetFilterSearch() {
    FilterDrones = {
        mobile: "",
        district: "",
        taluka: "",
        village: ""
    }
    DroneQuery = firebase.firestore().collection('DroneBookings').orderBy('date', 'desc');
    document.getElementById("resetFilters").classList.add("d-none");
    document.getElementById("orderbybutton").innerHTML = 'DESC <i class="fas fa-angle-double-down"></i>';
    document.getElementById("search-contact").value = '';
    document.getElementById("dropdown-vibag").innerText = 'विभाग';
    document.getElementById("dropdown-district").innerText = 'जिल्हा';
    document.getElementById("dropdown-taluka").innerText = 'तालुका';
    document.getElementById("dropdown-village").innerText = 'गाव';

    renderDroneBookings();
}


async function filterbutton() {
    $("#FilterModal").modal("show");
    await renderDroneFilters();
}

async function renderDroneFilters() {
    await RenderVibhag();
}


$("#search-contact").on('input', (e) => {
    const value = e.target.value.trim();

    if (!value) {
        FilterDrones.mobile = '';
        return;
    }

    FilterDrones.mobile = value;
});

function RenderVibhag() {

    firebase.firestore().collection("SaatBara").orderBy('no', 'asc').get().then((querySnapshot) => {
        return querySnapshot.docs.map((doc) => {
            return {
                id: doc.id,
                name: doc.data().name
            }
        });
    }).then((Vibhag_List) => {
        const vibhags = []
        Vibhag_List.forEach((data) => {
            vibhags.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
        })
        $('#menuItems-vibag').html(vibhags.join(""))
        $('#menuItems-vibag').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdown-vibag').innerText = `${e.target.value}`;
            document.getElementById('dropdown-district').disabled = false;
            $("#dropdown-vibag").dropdown('toggle');
            document.getElementById('dropdown-taluka').disabled = true;
            document.getElementById('dropdown-village').disabled = true;
            document.getElementById('dropdown-village').innerText = `गाव`;
            document.getElementById('dropdown-district').innerText = `जिल्हा`;
            FilterDrones.district = '';
            FilterDrones.taluka = '';
            FilterDrones.village = '';
            Districts_(e.target.id);
        })
        $('#search-vibag').on('input', function (e) {
            const searchTerm = e.target.value;
            const filteredUserTypes = Vibhag_List.filter((type) =>
                type.name.includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`
            );
            $('#menuItems-vibag').html(filteredContents.join(''));
        });
    })


}

async function Districts_(vibhag) {

    if (!vibhag) return;

    firebase.firestore().collection("SaatBara").doc(vibhag).collection('District').get().then((querySnapshot) => {
        return querySnapshot.docs.map((doc) => {
            return {
                id: doc.id,
                name: doc.data().name
            }
        })
    }).then((District_List) => {
        const districts = []
        District_List.forEach((data) => {
            districts.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}" />`)
        })
        $('#menuItems-district').html(districts.join(""))
        $('#menuItems-district').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdown-district').innerText = `${e.target.value}`;
            document.getElementById('dropdown-taluka').disabled = false;
            $("#dropdown-district").dropdown('toggle');
            document.getElementById('dropdown-village').disabled = true;
            document.getElementById('dropdown-taluka').innerText = `तालुका`;
            FilterDrones.district = e.target.value;
            FilterDrones.taluka = '';
            FilterDrones.village = '';
            Talukas_(vibhag, e.target.id);
        })
        $('#search-district').on('input', function (e) {
            const searchTerm = e.target.value;
            const filteredUserTypes = District_List.filter((type) =>
                type.name.includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}" />`
            );
            $('#menuItems-district').html(filteredContents.join(''));
        });
    })
}

function Talukas_(vibhag, district) {
    if (district) {
        firebase.firestore().collection("SaatBara").doc(vibhag).collection('District').doc(district).collection('Talukas').get().then((querySnapshot) => {
            return querySnapshot.docs.map((doc) => {
                return {
                    id: doc.id,
                    name: doc.data().dtname
                }
            })
        }).then((Tahsil_List) => {
            const talukas = []
            Tahsil_List.forEach((data) => {
                talukas.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
            })
            $('#menuItems-taluka').html(talukas.join(""))
            $('#menuItems-taluka').on('click', '.dropdown-item', function (e) {
                document.getElementById('dropdown-taluka').innerText = `${e.target.value}`;
                document.getElementById('dropdown-village').disabled = false;
                $("#dropdown-taluka").dropdown('toggle');
                document.getElementById('dropdown-village').innerText = `गाव`;
                FilterDrones.taluka = e.target.value;
                FilterDrones.village = '';
                Villages_(vibhag, district, e.target.id);

            })
            $('#search-taluka').on('input', function (e) {
                const searchTerm = e.target.value;
                const filteredUserTypes = Tahsil_List.filter((type) =>
                    type.includes(searchTerm)
                );
                const filteredContents = filteredUserTypes.map(
                    (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
                );
                $('#menuItems-taluka').html(filteredContents.join(''));
            });
        })
    }
}

function Villages_(vibhag, district, taluka) {
    if (taluka) {
        firebase.firestore().collection("SaatBara").doc(vibhag).collection('District').doc(district).collection('Talukas').doc(taluka).collection('Villages').get().then((querySnapshot) => {
            return querySnapshot.docs.map((doc) => {
                return {
                    id: doc.id,
                    name: doc.data().village_name
                }
            })
        }).then((Village_List) => {
            const village = []
            Village_List.forEach((data) => {
                village.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
            })
            $('#menuItems-village').html(village.join(""))
            $('#menuItems-village').on('click', '.dropdown-item', function (e) {
                document.getElementById('dropdown-village').innerText = `${e.target.value}`;
                $("#dropdown-village").dropdown('toggle');
                FilterDrones.village = e.target.value;
            })
            $('#search-village').on('input', function (e) {
                const searchTerm = e.target.value;
                const filteredUserTypes = Village_List.filter((type) =>
                    type.name.includes(searchTerm)
                );
                const filteredContents = filteredUserTypes.map(
                    (data) => `<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`
                );
                $('#menuItems-village').html(filteredContents.join(''));
            });
        })
    }
}

async function orderbybutton() {
    const orderBtn = document.getElementById("orderbybutton");
    const currentOrder = orderBtn.getAttribute("data-optionorder");

    // Toggle order
    const newOrder = currentOrder === "desc" ? "asc" : "desc";
    orderBtn.setAttribute("data-optionorder", newOrder);

    // Update button text
    orderBtn.innerHTML = newOrder.toUpperCase() +
        ' <i class="fas ' + (newOrder === "desc" ? 'fa-angle-double-down' : 'fa-angle-double-up') + '"></i>';

    // (Optional) Log or call a function to apply this order
    // console.log("Order changed to:", newOrder);
    await ApplyFilter();
}


async function ApplyFilter() {
    try {
        const orderBtn = document.getElementById("orderbybutton");
        const currentOrder = orderBtn.getAttribute("data-optionorder");
        // console.log(currentOrder);

        DroneQuery = firebase.firestore()
            .collection('DroneBookings')
            .orderBy('date', currentOrder);

        // Validate and build query based on filters
        for (const key of Object.keys(FilterDrones)) {
            const value = FilterDrones[key]?.trim();
            if (!value) continue;

            if (key === 'mobile') {
                if (!/^\d{10}$/.test(value)) {
                    alert("Please enter a valid 10-digit contact number.");
                    return;
                }
                DroneQuery = DroneQuery.where('address.mobile', '==', value);
            }

            if (key === 'district') {
                DroneQuery = DroneQuery.where('address.district', '==', value);
            }
            if (key === 'taluka') {
                DroneQuery = DroneQuery.where('address.taluka', '==', value);
            }
            if (key === 'village') {
                DroneQuery = DroneQuery.where('address.village', '==', value);
            }

        }

        document.getElementById("resetFilters").classList.remove("d-none");

        await handleFilterContent();

        // Execute query
        // const querySnapshot = await DroneQuery.get();

        // if (querySnapshot.empty) {
        //     console.log("No matching drone bookings found.");
        //     return;
        // }

        // querySnapshot.forEach((doc) => {
        //     console.log("Booking ID:", doc.id, "Data:", doc.data());
        // });

    } catch (error) {
        console.error("Error applying filters:", error);
    }
}

async function handleFilterContent() {
    pagestatus = 0;
    paginationIndex = 0;
    tempcoll = [];
    orginalcollection = [];
    serialNumber = 0;

    DroneQuery.limit(10).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        querySnapshot.forEach((doc) => {
            tempcoll.push({
                id: doc.id,
                serialNumber: ++serialNumber,
                ...doc.data()
            });
        })
    }).then(() => {
        if (tempcoll.length > 0) {
            orginalcollection[pagestatus] = tempcoll;
            console.log(orginalcollection);
            $("#renderDroneBookings").html('');
            renderDroneProducts(orginalcollection, pagestatus);
            document.getElementById('dronescollection').classList.remove('d-none');
            document.getElementById('NextBt').disabled = false;
            document.getElementById('NoProduct').classList.add('d-none');
            document.getElementById('renderDroneBookings').classList.remove('d-none');
        } else {
            document.getElementById('NextBt').disabled = true;
            document.getElementById('NoProduct').classList.remove('d-none');
            document.getElementById('renderDroneBookings').classList.add('d-none');
            document.getElementById('dronescollection').classList.add('d-none');
        }
    })
}